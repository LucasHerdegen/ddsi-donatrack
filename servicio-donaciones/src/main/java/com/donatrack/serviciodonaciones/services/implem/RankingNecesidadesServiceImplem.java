package com.donatrack.serviciodonaciones.services.implem;

import com.donatrack.serviciodonaciones.batch.AsignacionAsyncDispatcher;
import com.donatrack.serviciodonaciones.batch.AsignacionDonacionesJob;
import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.RankingNecesidadItem;
import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.RankingNecesidades;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.RankingNecesidadesDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
import com.donatrack.serviciodonaciones.exceptions.DonacionNullException;
import com.donatrack.serviciodonaciones.exceptions.EntidadBeneficiariaNullException;
import com.donatrack.serviciodonaciones.exceptions.InvalidTransitionException;
import com.donatrack.serviciodonaciones.mappers.DonacionSegmentadaMapper;
import com.donatrack.serviciodonaciones.mappers.DonanteMapper;
import com.donatrack.serviciodonaciones.mappers.NecesidadMapper;
import com.donatrack.serviciodonaciones.mappers.RankingNecesidadesMapper;
import com.donatrack.serviciodonaciones.repositories.DonacionEntranteRepository;
import com.donatrack.serviciodonaciones.repositories.DonacionSegmentadaRepository;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import com.donatrack.serviciodonaciones.repositories.NecesidadMaterialRepository;
import com.donatrack.serviciodonaciones.repositories.RankingNecesidadesRepository;
import com.donatrack.serviciodonaciones.services.DonacionService;
import com.donatrack.serviciodonaciones.services.RankingNecesidadesService;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RankingNecesidadesServiceImplem implements RankingNecesidadesService {

  private final RankingNecesidadesRepository rankingRepository;
  private final RankingNecesidadesMapper rankingMapper;
  private final DonacionSegmentadaMapper donacionMapper;
  private final NecesidadMapper necesidadMapper;
  private final DonacionSegmentadaRepository donacionSegmentadaRepository;
  private final NecesidadMaterialRepository necesidadMaterialRepository;
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
  private final DonacionService donacionService;
  private final DonacionEntranteRepository donacionEntranteRepository;
  private final DonanteMapper donanteMapper;
  private final AsignacionDonacionesJob asignacionJob;
  private final AsignacionAsyncDispatcher asignacionAsyncDispatcher;

  @Override
  @Transactional(readOnly = true)
  public RankingNecesidadesDto getRanking(Long id) {
    RankingNecesidades ranking = rankingRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Ranking con id " + id + " no encontrado"));

    Map<Long, EntidadBeneficiaria> entidadPorNecesidad = cargarMapaEntidadesPorNecesidad();
    return mapRankingToDto(ranking, entidadPorNecesidad);
  }

  @Override
  @Transactional(readOnly = true)
  public List<RankingNecesidadesDto> getRankingsPorDonacion(Long donacionId) {
    List<RankingNecesidades> rankings = rankingRepository.findByDonacionIdOrderByIdAsc(donacionId);
    if (rankings == null || rankings.isEmpty()) {
      return Collections.emptyList();
    }

    Map<Long, EntidadBeneficiaria> entidadPorNecesidad = cargarMapaEntidadesPorNecesidad();
    return rankings.stream()
        .map(ranking -> mapRankingToDto(ranking, entidadPorNecesidad))
        .toList();
  }

  @Override
  @Transactional
  public DonacionSegmentadaDto asignarDonacionANecesidad(
      Long donacionId,
      Long necesidadMaterialId) {
    DonacionSegmentada donacion = donacionSegmentadaRepository.findById(donacionId)
        .orElseThrow(() -> new DonacionNullException(
            "Donación con id " + donacionId + " no encontrada"));

    if (donacion.getTipoEstado() != TipoEstadoDonacion.EN_DEPOSITO) {
      throw new InvalidTransitionException(
          "Solo se pueden asignar donaciones que se encuentren en estado «En depósito».");
    }

    NecesidadMaterial necesidad = necesidadMaterialRepository.findById(necesidadMaterialId)
        .orElseThrow(() -> new IllegalArgumentException(
            "Necesidad material con id " + necesidadMaterialId + " no encontrada"));

    LocalDate hoy = LocalDate.now();
    final boolean renovo = necesidad.renovarSiCorresponde(hoy);

    if (donacion.getSubcategoria() != null && necesidad.getSubcategoria() != null
        && !Objects.equals(
            donacion.getSubcategoria().getId(),
            necesidad.getSubcategoria().getId())) {
      throw new InvalidTransitionException(
          "La subcategoría de la necesidad no coincide con la de la donación");
    }

    if (necesidad.estaCerrada()) {
      throw new InvalidTransitionException(
          "La necesidad extraordinaria seleccionada ya se encuentra satisfecha y cerrada");
    }

    if (!necesidad.estaActivaParaMatchmaking(hoy)) {
      throw new InvalidTransitionException(
          "La necesidad recurrente seleccionada ya se encuentra cubierta en el período vigente");
    }

    long enCamino = necesidad.getId() != null
        ? donacionSegmentadaRepository.sumarCantidadComprometidaPorNecesidad(
            necesidad.getId(),
            DonacionSegmentadaRepository.ESTADOS_COMPROMETIDOS_EN_CURSO)
        : 0L;
    int enCaminoAcotado = (int) Math.min(Integer.MAX_VALUE, Math.max(0L, enCamino));
    if (necesidad.getCantidadRestanteDisponible(enCaminoAcotado) <= 0) {
      throw new InvalidTransitionException(
          "La necesidad seleccionada ya tiene cobertura completa entre recibidas y en camino");
    }

    final EntidadBeneficiaria entidad = entidadBeneficiariaRepository
        .findByNecesidadId(necesidadMaterialId)
        .orElseGet(() -> entidadBeneficiariaRepository.findAll().stream()
            .filter(e -> e.getNecesidades() != null && e.getNecesidades().stream()
                .anyMatch(n -> n.getId() != null && n.getId().equals(necesidadMaterialId)))
            .findFirst()
            .orElseThrow(() -> new EntidadBeneficiariaNullException(
                "No se encontró una entidad beneficiaria asociada a la necesidad material")));

    if (renovo) {
      necesidadMaterialRepository.save(necesidad);
    }
    donacion.setNecesidadMaterial(necesidad);
    donacionSegmentadaRepository.save(donacion);

    ComandoTransicionDto comandoTransicion = new ComandoTransicionDto(
        ComandoTransicion.ASIGNAR,
        null,
        entidad.getId(),
        null);

    DonacionSegmentadaDto resultado =
        donacionService.changeDonacionState(donacionId, comandoTransicion);
    rankingRepository.deleteByDonacionId(donacionId);
    return resultado;
  }

  @Override
  public boolean ejecutarAsignacionAsync() {
    if (asignacionJob.estaEjecutando() || !asignacionJob.intentarReservarEjecucion()) {
      return false;
    }
    try {
      asignacionAsyncDispatcher.ejecutarReservadoAsync();
      return true;
    } catch (RuntimeException ex) {
      asignacionJob.liberarReserva();
      throw ex;
    }
  }

  private Map<Long, EntidadBeneficiaria> cargarMapaEntidadesPorNecesidad() {
    Map<Long, EntidadBeneficiaria> mapa = new HashMap<>();
    for (EntidadBeneficiaria entidad : entidadBeneficiariaRepository.findAll()) {
      if (entidad == null || entidad.getNecesidades() == null) {
        continue;
      }
      for (NecesidadMaterial necesidad : entidad.getNecesidades()) {
        if (necesidad != null && necesidad.getId() != null) {
          mapa.put(necesidad.getId(), entidad);
        }
      }
    }
    return mapa;
  }

  private RankingNecesidadesDto mapRankingToDto(
      RankingNecesidades ranking,
      Map<Long, EntidadBeneficiaria> entidadPorNecesidad) {
    DonacionSegmentada donacion = ranking.getDonacion();
    DonacionSegmentadaDto donacionDto = null;

    if (donacion != null) {
      DonanteDto donanteDto = null;
      String descripcionDonacion = null;
      if (donacion.getId() != null) {
        DonacionEntrante entrante =
            donacionEntranteRepository.findByDonacionSegmentadaId(donacion.getId()).orElse(null);
        if (entrante != null) {
          descripcionDonacion = entrante.getDescripcion();
          if (entrante.getDonante() != null) {
            donanteDto = donanteMapper.donanteToDonanteDto(entrante.getDonante());
          }
        }
      }
      donacionDto = donacionMapper.donacionSegmentadaToDonacionSegmentadaDto(
          donacion,
          donanteDto,
          descripcionDonacion);
    }

    List<NecesidadMaterialDto> necesidadesDto;
    List<RankingNecesidadItem> items = ranking.getItems();
    Map<Long, Integer> enCaminoPorNecesidad =
        cargarMapaEnCamino(ranking, items);
    if (!items.isEmpty()) {
      necesidadesDto = items.stream()
          .map(item -> mapItemConEnCamino(item, entidadPorNecesidad, enCaminoPorNecesidad))
          .toList();
    } else if (ranking.getRankingNecesidades() != null) {
      necesidadesDto = ranking.getRankingNecesidades().stream()
          .map(necesidad -> mapNecesidadConEnCamino(
              necesidad, entidadPorNecesidad, enCaminoPorNecesidad))
          .toList();
    } else {
      necesidadesDto = Collections.emptyList();
    }

    return rankingMapper.rankingNecesidadesToRankingNecesidadesDto(
        ranking,
        donacionDto,
        necesidadesDto);
  }

  private Map<Long, Integer> cargarMapaEnCamino(
      RankingNecesidades ranking,
      List<RankingNecesidadItem> items) {
    List<Long> ids = !items.isEmpty()
        ? items.stream()
            .map(RankingNecesidadItem::getNecesidad)
            .filter(Objects::nonNull)
            .map(NecesidadMaterial::getId)
            .filter(Objects::nonNull)
            .distinct()
            .toList()
        : (ranking.getRankingNecesidades() != null
            ? ranking.getRankingNecesidades().stream()
                .filter(Objects::nonNull)
                .map(NecesidadMaterial::getId)
                .filter(Objects::nonNull)
                .distinct()
                .toList()
            : List.of());
    return DonacionSegmentadaRepository.mapearCompromisosEnCamino(
        donacionSegmentadaRepository, ids);
  }

  private NecesidadMaterialDto mapItemConEnCamino(
      RankingNecesidadItem item,
      Map<Long, EntidadBeneficiaria> entidadPorNecesidad,
      Map<Long, Integer> enCaminoPorNecesidad) {
    NecesidadMaterial necesidad = item.getNecesidad();
    EntidadBeneficiaria entidad = necesidad != null && necesidad.getId() != null
        ? entidadPorNecesidad.get(necesidad.getId())
        : null;
    int enCamino = necesidad != null && necesidad.getId() != null
        ? enCaminoPorNecesidad.getOrDefault(necesidad.getId(), 0)
        : 0;
    return enCamino > 0
        ? necesidadMapper.necesidadToNecesidadDto(necesidad, entidad, item, enCamino)
        : necesidadMapper.necesidadToNecesidadDto(necesidad, entidad, item);
  }

  private NecesidadMaterialDto mapNecesidadConEnCamino(
      NecesidadMaterial necesidad,
      Map<Long, EntidadBeneficiaria> entidadPorNecesidad,
      Map<Long, Integer> enCaminoPorNecesidad) {
    EntidadBeneficiaria entidad = necesidad != null && necesidad.getId() != null
        ? entidadPorNecesidad.get(necesidad.getId())
        : null;
    int enCamino = necesidad != null && necesidad.getId() != null
        ? enCaminoPorNecesidad.getOrDefault(necesidad.getId(), 0)
        : 0;
    if (entidad == null && enCamino <= 0) {
      return necesidadMapper.necesidadToNecesidadDto(necesidad);
    }
    return enCamino > 0
        ? necesidadMapper.necesidadToNecesidadDto(necesidad, entidad, null, enCamino)
        : necesidadMapper.necesidadToNecesidadDto(necesidad, entidad, null);
  }
}
