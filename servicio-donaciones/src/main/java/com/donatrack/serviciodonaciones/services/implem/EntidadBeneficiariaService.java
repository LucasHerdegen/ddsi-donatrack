package com.donatrack.serviciodonaciones.services.implem;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.DonacionesAsignadasDto;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaDto;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaRequestDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.donatrack.serviciodonaciones.exceptions.EntidadBeneficiariaNullException;
import com.donatrack.serviciodonaciones.mappers.EntidadBeneficiariaMapper;
import com.donatrack.serviciodonaciones.mappers.UbicacionMapper;
import com.donatrack.serviciodonaciones.repositories.DonacionEntranteRepository;
import com.donatrack.serviciodonaciones.repositories.DonacionSegmentadaRepository;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EntidadBeneficiariaService {

  private final EntidadBeneficiariaRepository repository;
  private final EntidadBeneficiariaMapper mapper;
  private final UbicacionMapper ubicacionMapper;
  private final DonacionSegmentadaRepository donacionSegmentadaRepository;
  private final DonacionEntranteRepository donacionEntranteRepository;

  public EntidadBeneficiariaDto crear(EntidadBeneficiariaRequestDto dto) {
    return crear(dto, null);
  }

  public EntidadBeneficiariaDto crear(EntidadBeneficiariaRequestDto dto, Long usuarioId) {
    EntidadBeneficiaria entidad = new EntidadBeneficiaria(
        dto.razonSocial(),
        ubicacionMapper.ubicacionDtoToUbicacion(dto.ubicacion()));
    Long id = dto.id();
    if (id == null) {
      Long maxId = repository.findMaxId();
      id = (maxId != null ? maxId : 0L) + 1L;
    }
    entidad.setId(id);
    Long usuarioEfectivo = usuarioId != null
        ? usuarioId
        : (dto.usuarioId() != null ? dto.usuarioId() : dto.id());
    entidad.setUsuarioId(usuarioEfectivo);
    entidad.setNecesidades(new ArrayList<>());
    EntidadBeneficiaria saved = repository.save(entidad);
    return mapper.entidadToEntidadDto(saved);
  }

  @Transactional
  public EntidadBeneficiariaDto getById(Long id) {
    EntidadBeneficiaria entidad = repository.findById(id)
        .orElseThrow(() -> new EntidadBeneficiariaNullException("Entidad no encontrada"));
    renovarNecesidadesSiCorresponde(entidad, LocalDate.now());
    return enriquecerConEnCamino(mapper.entidadToEntidadDto(entidad));
  }

  @Transactional
  public Optional<EntidadBeneficiariaDto> getByUsuarioId(Long usuarioId) {
    if (usuarioId == null) {
      return Optional.empty();
    }
    Optional<EntidadBeneficiaria> encontrada = repository.findByUsuarioId(usuarioId)
        .or(() -> repository.findById(usuarioId)
            .filter(e -> e.getUsuarioId() == null
                || Objects.equals(e.getUsuarioId(), usuarioId)));
    LocalDate hoy = LocalDate.now();
    encontrada.ifPresent(entidad -> renovarNecesidadesSiCorresponde(entidad, hoy));
    return encontrada
        .map(mapper::entidadToEntidadDto)
        .map(this::enriquecerConEnCamino);
  }

  @Transactional
  public List<EntidadBeneficiariaDto> getAll(String razonSocial) {
    List<EntidadBeneficiaria> entidades;

    if (razonSocial != null && !razonSocial.trim().isEmpty()) {
      entidades = repository.buscarPorFiltros(razonSocial);
    } else {
      entidades = repository.findAll();
    }

    LocalDate hoy = LocalDate.now();
    for (EntidadBeneficiaria entidad : entidades) {
      renovarNecesidadesSiCorresponde(entidad, hoy);
    }

    List<EntidadBeneficiariaDto> dtos = entidades.stream()
        .map(mapper::entidadToEntidadDto)
        .toList();
    return enriquecerListaConEnCamino(dtos);
  }

  public EntidadBeneficiariaDto update(Long id, EntidadBeneficiariaRequestDto dto) {
    EntidadBeneficiaria entidad = repository.findById(id)
        .orElseThrow(() -> new EntidadBeneficiariaNullException("Entidad no encontrada"));

    entidad.setRazonSocial(dto.razonSocial());
    entidad.setUbicacion(ubicacionMapper.ubicacionDtoToUbicacion(dto.ubicacion()));

    EntidadBeneficiaria updated = repository.save(entidad);
    return mapper.entidadToEntidadDto(updated);
  }

  public void delete(Long id) {
    repository.deleteById(id);
  }

  @Transactional(readOnly = true)
  public List<DonacionesAsignadasDto> getDonacionesAsignadas(
      Long idEntidad,
      Integer page,
      Integer size) {
    if (!repository.existsById(idEntidad)) {
      throw new EntidadBeneficiariaNullException("Entidad no encontrada");
    }

    List<DonacionSegmentada> donaciones =
        donacionSegmentadaRepository.findByEntidadBeneficiariaId(idEntidad);
    if (donaciones == null || donaciones.isEmpty()) {
      return Collections.emptyList();
    }

    List<DonacionesAsignadasDto> dtos = new ArrayList<>(donaciones.stream()
        .map(ds -> {
          String descripcion = donacionEntranteRepository
              .findByDonacionSegmentadaId(ds.getId())
              .map(DonacionEntrante::getDescripcion)
              .orElse(null);
          if (descripcion == null || descripcion.trim().isEmpty()) {
            descripcion = ds.getSubcategoria() != null
                ? ds.getSubcategoria().getNombre()
                : "Donación #" + ds.getId();
          }

          return DonacionesAsignadasDto.builder()
              .id(ds.getId())
              .descripcion(descripcion)
              .estado(ds.getTipoEstado() != null ? ds.getTipoEstado().name() : null)
              .fechaIngreso(ds.getFechaIngreso())
              .cantidadItems(ds.cantidad())
              .justificacion(ds.getJustificacion())
              .build();
        })
        .toList());

    if (size != null && size > 0) {
      int pageIndex = (page != null && page > 0) ? page - 1 : 0;
      int fromIndex = pageIndex * size;
      if (fromIndex >= dtos.size()) {
        return Collections.emptyList();
      }
      int toIndex = Math.min(fromIndex + size, dtos.size());
      return dtos.subList(fromIndex, toIndex);
    }

    return dtos;
  }

  private void renovarNecesidadesSiCorresponde(EntidadBeneficiaria entidad, LocalDate hoy) {
    if (entidad == null || entidad.getNecesidades() == null) {
      return;
    }
    for (NecesidadMaterial necesidad : entidad.getNecesidades()) {
      if (necesidad != null) {
        necesidad.renovarSiCorresponde(hoy);
      }
    }
  }

  private EntidadBeneficiariaDto enriquecerConEnCamino(EntidadBeneficiariaDto dto) {
    if (dto == null) {
      return null;
    }
    List<EntidadBeneficiariaDto> lista = enriquecerListaConEnCamino(List.of(dto));
    return lista.isEmpty() ? dto : lista.getFirst();
  }

  private List<EntidadBeneficiariaDto> enriquecerListaConEnCamino(
      List<EntidadBeneficiariaDto> dtos) {
    if (dtos == null || dtos.isEmpty()) {
      return dtos;
    }
    List<Long> necesidadIds = dtos.stream()
        .filter(Objects::nonNull)
        .filter(d -> d.getNecesidades() != null)
        .flatMap(d -> d.getNecesidades().stream())
        .filter(Objects::nonNull)
        .map(NecesidadMaterialDto::id)
        .filter(Objects::nonNull)
        .distinct()
        .toList();
    Map<Long, Integer> enCamino =
        DonacionSegmentadaRepository.mapearCompromisosEnCamino(
            donacionSegmentadaRepository, necesidadIds);
    if (enCamino.isEmpty()) {
      return dtos;
    }
    return dtos.stream()
        .map(dto -> actualizarNecesidadesDto(dto, enCamino))
        .toList();
  }

  private EntidadBeneficiariaDto actualizarNecesidadesDto(
      EntidadBeneficiariaDto dto,
      Map<Long, Integer> enCamino) {
    if (dto == null || dto.getNecesidades() == null || dto.getNecesidades().isEmpty()) {
      return dto;
    }
    List<NecesidadMaterialDto> necesidadesActualizadas = dto.getNecesidades().stream()
        .map(n -> n != null && n.id() != null
            ? n.conCantidadEnCamino(enCamino.getOrDefault(n.id(), 0))
            : n)
        .toList();
    return EntidadBeneficiariaDto.builder()
        .id(dto.getId())
        .usuarioId(dto.getUsuarioId())
        .razonSocial(dto.getRazonSocial())
        .ubicacion(dto.getUbicacion())
        .necesidades(necesidadesActualizadas)
        .build();
  }
}
