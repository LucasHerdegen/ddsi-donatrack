package com.donatrack.serviciodonaciones.services.implem;

import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialQueryDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialRequestDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.SubcategoriaRefDto;
import com.donatrack.serviciodonaciones.exceptions.EntidadBeneficiariaNullException;
import com.donatrack.serviciodonaciones.exceptions.SubcategoriaNullException;
import com.donatrack.serviciodonaciones.exceptions.UnauthorizedAccessException;
import com.donatrack.serviciodonaciones.mappers.NecesidadMapper;
import com.donatrack.serviciodonaciones.repositories.DonacionSegmentadaRepository;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import com.donatrack.serviciodonaciones.repositories.NecesidadMaterialRepository;
import com.donatrack.serviciodonaciones.repositories.SubcategoriaRepository;
import com.donatrack.serviciodonaciones.security.JwtUserDto;
import com.donatrack.serviciodonaciones.services.NecesidadMaterialService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NecesidadMaterialServiceImplem implements NecesidadMaterialService {

  private static final int MAX_LONGITUD_NOMBRE = 120;

  private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
  private final SubcategoriaRepository subcategoriaRepository;
  private final NecesidadMaterialRepository necesidadMaterialRepository;
  private final NecesidadMapper necesidadMapper;
  private final DonacionSegmentadaRepository donacionSegmentadaRepository;

  public NecesidadMaterialServiceImplem(
      EntidadBeneficiariaRepository entidadBeneficiariaRepository,
      SubcategoriaRepository subcategoriaRepository,
      NecesidadMaterialRepository necesidadMaterialRepository,
      NecesidadMapper necesidadMapper) {
    this(
        entidadBeneficiariaRepository,
        subcategoriaRepository,
        necesidadMaterialRepository,
        necesidadMapper,
        null);
  }

  @Autowired
  public NecesidadMaterialServiceImplem(
      EntidadBeneficiariaRepository entidadBeneficiariaRepository,
      SubcategoriaRepository subcategoriaRepository,
      NecesidadMaterialRepository necesidadMaterialRepository,
      NecesidadMapper necesidadMapper,
      DonacionSegmentadaRepository donacionSegmentadaRepository) {
    this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
    this.subcategoriaRepository = subcategoriaRepository;
    this.necesidadMaterialRepository = necesidadMaterialRepository;
    this.necesidadMapper = necesidadMapper;
    this.donacionSegmentadaRepository = donacionSegmentadaRepository;
  }

  @Override
  @Transactional
  public NecesidadMaterialDto registrarNecesidad(
      Long idEntidad,
      NecesidadMaterialRequestDto dto) {
    EntidadBeneficiaria entidad = entidadBeneficiariaRepository.findById(idEntidad)
        .orElseThrow(() ->
            new EntidadBeneficiariaNullException("La entidad beneficiaria no fue encontrada"));

    Subcategoria subcategoria = resolverSubcategoria(dto.getSubcategoria());
    LocalDate hoy = dto.getFecha() != null ? dto.getFecha() : LocalDate.now();
    String nombre = resolverNombre(dto, subcategoria);
    String descripcion = resolverDescripcion(dto, nombre);

    NecesidadMaterial necesidad = new NecesidadMaterial();
    necesidad.setNombre(nombre);
    necesidad.setDescripcion(descripcion);
    necesidad.setSubcategoria(subcategoria);
    necesidad.setCantidadSolicitada(dto.getCantidadSolicitada());
    necesidad.setCantidadRecibida(0);
    necesidad.setEsUrgente(dto.isEsUrgente());
    necesidad.setEsRecurrente(dto.isEsRecurrente());
    necesidad.setFecha(hoy);
    necesidad.setPeriodosRenovados(0);

    if (dto.isEsRecurrente()) {
      if (dto.getPeriodicidad() == null) {
        throw new IllegalArgumentException(
            "La periodicidad es obligatoria para una necesidad recurrente");
      }
      necesidad.setPeriodicidad(dto.getPeriodicidad());
      necesidad.inicializarPeriodicidad();
      necesidad.setMotivo(null);
      necesidad.setFechaLimite(null);
    } else {
      necesidad.setMotivo(dto.getMotivo() != null ? dto.getMotivo().trim() : null);
      necesidad.setFechaLimite(dto.getFechaLimite());
      necesidad.inicializarPeriodicidad();
    }

    entidad.agregarNecesidad(necesidad);
    EntidadBeneficiaria saved = entidadBeneficiariaRepository.saveAndFlush(entidad);
    List<NecesidadMaterial> necesidadesSaved = saved.getNecesidades();
    NecesidadMaterial persistida =
        (necesidadesSaved != null && !necesidadesSaved.isEmpty())
            ? necesidadesSaved.getLast()
            : necesidad;

    return necesidadMapper.necesidadToNecesidadDto(persistida, entidad, null);
  }

  @Override
  @Transactional
  public List<NecesidadMaterialDto> getNecesidadesPorEntidad(
      Long idEntidad,
      NecesidadMaterialQueryDto query) {
    EntidadBeneficiaria entidad = entidadBeneficiariaRepository.findById(idEntidad)
        .orElseThrow(() ->
            new EntidadBeneficiariaNullException("La entidad beneficiaria no fue encontrada"));

    List<NecesidadMaterial> necesidades = entidad.getNecesidades();
    if (necesidades == null || necesidades.isEmpty()) {
      return Collections.emptyList();
    }

    LocalDate hoy = LocalDate.now();
    for (NecesidadMaterial necesidad : necesidades) {
      if (necesidad.renovarSiCorresponde(hoy)) {
        necesidadMaterialRepository.save(necesidad);
      }
    }

    Stream<NecesidadMaterial> stream = necesidades.stream();

    if (query != null) {
      stream = aplicarFiltros(stream, query);
    }

    List<NecesidadMaterial> filtered = new ArrayList<>(stream.toList());

    if (query != null && query.getSize() != null && query.getSize() > 0) {
      int pageIndex = 0;
      if (query.getPage() != null && query.getPage() > 0) {
        pageIndex = query.getPage() - 1;
      }
      int fromIndex = pageIndex * query.getSize();
      if (fromIndex >= filtered.size()) {
        return Collections.emptyList();
      }
      int toIndex = Math.min(fromIndex + query.getSize(), filtered.size());
      filtered = filtered.subList(fromIndex, toIndex);
    }

    List<Long> necesidadIds = filtered.stream()
        .map(NecesidadMaterial::getId)
        .filter(Objects::nonNull)
        .toList();
    Map<Long, Integer> enCaminoPorNecesidad =
        DonacionSegmentadaRepository.mapearCompromisosEnCamino(
            donacionSegmentadaRepository, necesidadIds);

    return filtered.stream()
        .map(n -> {
          int enCamino = n.getId() != null
              ? enCaminoPorNecesidad.getOrDefault(n.getId(), 0)
              : 0;
          return enCamino > 0
              ? necesidadMapper.necesidadToNecesidadDto(n, entidad, null, enCamino)
              : necesidadMapper.necesidadToNecesidadDto(n, entidad, null);
        })
        .toList();
  }

  @Override
  @Transactional
  public void aumentarCantidadNecesidad(Long idEntidad, Long idNecesidad, int nuevaCantidad) {
    entidadBeneficiariaRepository.findById(idEntidad)
        .orElseThrow(() ->
            new EntidadBeneficiariaNullException("La entidad beneficiaria no fue encontrada"));

    if (!entidadBeneficiariaRepository.existeNecesidadEnEntidad(idEntidad, idNecesidad)) {
      throw new IllegalArgumentException(
          "La necesidad indicada no pertenece a la entidad beneficiaria " + idEntidad);
    }

    NecesidadMaterial necesidad = necesidadMaterialRepository.findById(idNecesidad)
        .orElseThrow(() ->
            new IllegalArgumentException("La necesidad con id " + idNecesidad + " no existe"));

    necesidad.renovarSiCorresponde(LocalDate.now());

    if (necesidad.estaCerrada()) {
      throw new IllegalArgumentException(
          "No se puede modificar una necesidad extraordinaria ya satisfecha y cerrada");
    }

    if (nuevaCantidad <= necesidad.getCantidadSolicitada()) {
      throw new IllegalArgumentException(
          "La nueva cantidad debe ser mayor a la cantidad actual ("
              + necesidad.getCantidadSolicitada() + ")");
    }

    necesidad.setCantidadSolicitada(nuevaCantidad);
    necesidadMaterialRepository.save(necesidad);
  }

  @Override
  @Transactional(readOnly = true)
  public void validarAccesoEntidad(Long idEntidad, JwtUserDto user) {
    if (user == null || user.getRol() == null) {
      throw new UnauthorizedAccessException(
          "Sólo un administrador o una entidad beneficiaria puede operar sobre necesidades");
    }
    String rolNormalizado =
        user.getRol().trim().replaceFirst("^ROLE_", "").toUpperCase(Locale.ROOT);
    if ("ADMIN".equals(rolNormalizado) || "ADMINISTRADOR".equals(rolNormalizado)) {
      return;
    }
    if (!"ENTIDAD_BENEFICIARIA".equals(rolNormalizado)) {
      throw new UnauthorizedAccessException(
          "Sólo un administrador o una entidad beneficiaria puede operar sobre necesidades");
    }
    if (user.getId() == null) {
      throw new UnauthorizedAccessException(
          "No se pudo verificar la identidad de la entidad beneficiaria");
    }
    EntidadBeneficiaria entidad = entidadBeneficiariaRepository.findById(idEntidad)
        .orElseThrow(() ->
            new EntidadBeneficiariaNullException("La entidad beneficiaria no fue encontrada"));
    if (!Objects.equals(entidad.getUsuarioIdEfectivo(), user.getId())) {
      throw new UnauthorizedAccessException(
          "No tenés permisos para gestionar necesidades de otra organización");
    }
  }

  private Subcategoria resolverSubcategoria(SubcategoriaRefDto ref) {
    if (ref == null) {
      throw new SubcategoriaNullException("La subcategoría es obligatoria");
    }
    Subcategoria subcategoria = null;
    if (ref.getId() != null) {
      subcategoria = subcategoriaRepository.findById(ref.getId()).orElse(null);
    }
    if (subcategoria == null && ref.getNombre() != null && !ref.getNombre().isBlank()) {
      subcategoria = subcategoriaRepository.findByNombre(ref.getNombre().trim());
    }
    if (subcategoria == null) {
      throw new SubcategoriaNullException(
          "La subcategoría especificada no existe en el sistema");
    }
    return subcategoria;
  }

  private String resolverNombre(NecesidadMaterialRequestDto dto, Subcategoria subcategoria) {
    if (dto.getNombre() != null && !dto.getNombre().isBlank()) {
      return acotarNombre(dto.getNombre().trim());
    }
    if (dto.getDescripcion() != null && !dto.getDescripcion().isBlank()) {
      return acotarNombre(dto.getDescripcion().trim());
    }
    return acotarNombre(subcategoria.getNombre());
  }

  private static String acotarNombre(String valor) {
    if (valor == null) {
      return null;
    }
    return valor.length() > MAX_LONGITUD_NOMBRE
        ? valor.substring(0, MAX_LONGITUD_NOMBRE)
        : valor;
  }

  private String resolverDescripcion(NecesidadMaterialRequestDto dto, String nombreFallback) {
    if (dto.getDescripcion() != null && !dto.getDescripcion().isBlank()) {
      return dto.getDescripcion().trim();
    }
    return nombreFallback;
  }

  private Stream<NecesidadMaterial> aplicarFiltros(
      Stream<NecesidadMaterial> stream,
      NecesidadMaterialQueryDto query) {
    if (query.getId() != null) {
      stream = stream.filter(n -> query.getId().equals(n.getId()));
    }
    if (query.getDescripcion() != null && !query.getDescripcion().trim().isEmpty()) {
      String filterDesc = query.getDescripcion().trim().toLowerCase(Locale.ROOT);
      stream = stream.filter(n -> n.getDescripcion() != null
          && n.getDescripcion().toLowerCase(Locale.ROOT).contains(filterDesc));
    }
    if (query.getSubcategoriaId() != null) {
      stream = stream.filter(n -> n.getSubcategoria() != null
          && query.getSubcategoriaId().equals(n.getSubcategoria().getId()));
    }
    if (query.getSubcategoriaNombre() != null
        && !query.getSubcategoriaNombre().trim().isEmpty()) {
      String filterSub = query.getSubcategoriaNombre().trim().toLowerCase(Locale.ROOT);
      stream = stream.filter(n -> n.getSubcategoria() != null
          && n.getSubcategoria().getNombre() != null
          && n.getSubcategoria().getNombre().toLowerCase(Locale.ROOT).contains(filterSub));
    }
    if (query.getCantidadSolicitada() != null) {
      stream = stream.filter(n -> n.getCantidadSolicitada() == query.getCantidadSolicitada());
    }
    if (query.getCantidadRecibida() != null) {
      stream = stream.filter(n -> n.getCantidadRecibida() == query.getCantidadRecibida());
    }
    if (query.getEsUrgente() != null) {
      stream = stream.filter(n -> n.isEsUrgente() == query.getEsUrgente());
    }
    if (query.getEsRecurrente() != null) {
      stream = stream.filter(n -> n.isEsRecurrente() == query.getEsRecurrente());
    }
    return stream;
  }
}
