package com.donatrack.serviciologistica.repositories;

import com.donatrack.serviciologistica.domain.transportes.Camion;

import java.util.List;

public interface CamionRepository {
  List<Camion> getCamionesDisponibles();

  Camion getCamionPorId(Long id);
}
