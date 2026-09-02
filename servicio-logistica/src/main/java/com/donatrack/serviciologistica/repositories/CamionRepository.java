package com.donatrack.serviciologistica.repositories;

import com.donatrack.serviciologistica.domain.transportes.Camion;

import com.donatrack.serviciologistica.dtos.camiones.CamionDto;
import java.util.List;

public interface CamionRepository {
  List<Camion> getCamionesDisponibles();
  Camion getCamionPorId(Long id);
  void guardarCamion(Camion camion);
  void eliminarCamion(Camion camion);
}
