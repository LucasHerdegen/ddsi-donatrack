package com.donatrack.serviciodonaciones.services.implem;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.RankingNecesidades;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.RankingNecesidadesDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
import com.donatrack.serviciodonaciones.mappers.DonacionSegmentadaMapper;
import com.donatrack.serviciodonaciones.mappers.NecesidadMapper;
import com.donatrack.serviciodonaciones.mappers.RankingNecesidadesMapper;
import com.donatrack.serviciodonaciones.repositories.DonacionSegmentadaRepository;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import com.donatrack.serviciodonaciones.repositories.NecesidadMaterialRepository;
import com.donatrack.serviciodonaciones.repositories.RankingNecesidadesRepository;
import com.donatrack.serviciodonaciones.services.DonacionService;
import com.donatrack.serviciodonaciones.services.RankingNecesidadesService;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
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

  @Override
  public RankingNecesidadesDto getRanking(Long id) {
    RankingNecesidades ranking = rankingRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Ranking con id " + id + " no encontrado"));

    return mapRankingToDto(ranking);
  }

  @Override
  public List<RankingNecesidadesDto> getRankingsPorDonacion(Long donacionId) {
    List<RankingNecesidades> rankings = rankingRepository.findByDonacionId(donacionId);
    if (rankings == null || rankings.isEmpty()) {
      return Collections.emptyList();
    }

    return rankings.stream()
        .map(this::mapRankingToDto)
        .collect(Collectors.toList());
  }

  @Override
  @Transactional
  public DonacionSegmentadaDto asignarDonacionANecesidad(Long donacionId, Long necesidadMaterialId) {
    DonacionSegmentada donacion = donacionSegmentadaRepository.findById(donacionId)
        .orElseThrow(() -> new RuntimeException("Donación con id " + donacionId + " no encontrada"));

    NecesidadMaterial necesidad = necesidadMaterialRepository.findById(necesidadMaterialId)
        .orElseThrow(() -> new RuntimeException("Necesidad material con id " + necesidadMaterialId + " no encontrada"));

    necesidad.asignarDonacion(donacion);
    necesidadMaterialRepository.save(necesidad);

    EntidadBeneficiaria entidad = entidadBeneficiariaRepository.findByNecesidadId(necesidadMaterialId)
        .orElseGet(() -> entidadBeneficiariaRepository.findAll().stream()
            .filter(e -> e.getNecesidades() != null && e.getNecesidades().stream()
                .anyMatch(n -> n.getId() != null && n.getId().equals(necesidadMaterialId)))
            .findFirst()
            .orElseThrow(() -> new RuntimeException("No se encontró una entidad beneficiaria asociada a la necesidad material")));

    ComandoTransicionDto comandoTransicion = new ComandoTransicionDto(
        ComandoTransicion.ASIGNAR,
        null,
        entidad.getId(),
        null
    );

    return donacionService.changeDonacionState(donacionId, comandoTransicion);
  }

  private RankingNecesidadesDto mapRankingToDto(RankingNecesidades ranking) {
    DonacionSegmentadaDto donacionDto = donacionMapper.donacionSegmentadaToDonacionSegmentadaDto(
        ranking.getDonacion(),
        null,
        null
    );

    List<NecesidadMaterialDto> necesidadesDto = ranking.getRankingNecesidades() != null
        ? ranking.getRankingNecesidades().stream()
            .map(necesidadMapper::necesidadToNecesidadDto)
            .collect(Collectors.toList())
        : Collections.emptyList();

    return rankingMapper.rankingNecesidadesToRankingNecesidadesDto(ranking, donacionDto, necesidadesDto);
  }
}