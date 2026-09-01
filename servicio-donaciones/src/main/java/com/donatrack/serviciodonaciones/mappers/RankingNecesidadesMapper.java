package com.donatrack.serviciodonaciones.mappers;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.RankingNecesidades;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.RankingNecesidadesDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RankingNecesidadesMapper {

  public RankingNecesidadesDto rankingNecesidadesToRankingNecesidadesDto(
      RankingNecesidades ranking,
      DonacionSegmentadaDto donacionDto,
      List<NecesidadMaterialDto> necesidadesDto) {

    return RankingNecesidadesDto.builder()
        .id(ranking.getId())
        .donacion(donacionDto)
        .necesidades(necesidadesDto)
        .build();
  }

  public RankingNecesidades rankingNecesidadesDtoToRankingNecesidades(
      RankingNecesidadesDto rankingDto,
      DonacionSegmentada donacion,
      List<NecesidadMaterial> necesidades) {

    RankingNecesidades ranking = new RankingNecesidades();
    ranking.setId(rankingDto.getId());
    ranking.setDonacion(donacion);
    ranking.setRankingNecesidades(necesidades);

    return ranking;
  }
}