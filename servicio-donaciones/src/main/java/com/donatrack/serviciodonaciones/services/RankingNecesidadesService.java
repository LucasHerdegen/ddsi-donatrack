package com.donatrack.serviciodonaciones.services;

import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.RankingNecesidadesDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import java.util.List;

public interface RankingNecesidadesService {
  RankingNecesidadesDto getRanking(Long id);

  List<RankingNecesidadesDto> getRankingsPorDonacion(Long donacionId);

  DonacionSegmentadaDto asignarDonacionANecesidad(Long donacionId, Long necesidadMaterialId);

  boolean ejecutarAsignacionAsync();
}
