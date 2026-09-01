package com.donatrack.serviciodonaciones.services;

import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.RankingNecesidadesDto;

public interface RankingNecesidadesService {
  RankingNecesidadesDto getRanking(Long id);
}