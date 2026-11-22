package com.donatrack.serviciodonaciones.mappers;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.RankingNecesidades;
import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.TipoAlgoritmoAsignacion;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.RankingNecesidadesDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class RankingNecesidadesMapper {

  public RankingNecesidadesDto rankingNecesidadesToRankingNecesidadesDto(
      RankingNecesidades ranking,
      DonacionSegmentadaDto donacionDto,
      List<NecesidadMaterialDto> necesidadesDto) {
    TipoAlgoritmoAsignacion tipo = ranking.getTipoAlgoritmo();
    List<NecesidadMaterialDto> necesidadesCopia =
        necesidadesDto != null ? List.copyOf(necesidadesDto) : List.of();

    return RankingNecesidadesDto.builder()
        .id(ranking.getId())
        .tipoAlgoritmo(tipo != null ? tipo.name() : null)
        .nombreAlgoritmo(tipo != null ? tipo.getNombreVisible() : "Algoritmo de recomendación")
        .descripcionAlgoritmo(tipo != null ? tipo.getDescripcion() : null)
        .fechaCalculo(ranking.getFechaCalculo())
        .donacion(donacionDto)
        .necesidades(necesidadesCopia)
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
