package com.donatrack.serviciodonaciones.services.implem;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.RankingNecesidades;
import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.RankingNecesidadesDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.donatrack.serviciodonaciones.mappers.DonacionSegmentadaMapper;
import com.donatrack.serviciodonaciones.mappers.NecesidadMapper;
import com.donatrack.serviciodonaciones.mappers.RankingNecesidadesMapper;
import com.donatrack.serviciodonaciones.repositories.RankingNecesidadesRepository;
import com.donatrack.serviciodonaciones.services.RankingNecesidadesService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RankingNecesidadesServiceImplem implements RankingNecesidadesService {

  private final RankingNecesidadesRepository rankingRepository;
  private final RankingNecesidadesMapper rankingMapper;
  private final DonacionSegmentadaMapper donacionMapper;
  private final NecesidadMapper necesidadMapper;

  @Override
  public RankingNecesidadesDto getRanking(Long id) {

    RankingNecesidades ranking = rankingRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Ranking con id " + id + " no encontrado"));

    DonacionSegmentadaDto donacionDto = donacionMapper.donacionSegmentadaToDonacionSegmentadaDto(
        ranking.getDonacion(),
        null,
        null
    );

    List<NecesidadMaterialDto> necesidadesDto = ranking.getRankingNecesidades().stream()
        .map(necesidadMapper::necesidadToNecesidadDto)
        .collect(Collectors.toList());

    return rankingMapper.rankingNecesidadesToRankingNecesidadesDto(ranking, donacionDto, necesidadesDto);
  }
}