package com.donatrack.serviciologistica.services;

import com.donatrack.serviciologistica.dtos.camiones.CamionDto;

public interface CamionService {
  CamionDto obtenerCamion(Long id);
  void crearCamion(CamionDto camion);
  void modificarCamion(Long id, CamionDto camionDto);
  void eliminarCamion(Long id);
}
