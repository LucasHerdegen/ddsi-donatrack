package com.donatrack.serviciologistica.services;

import com.donatrack.serviciologistica.dtos.camiones.CamionDto;
import com.donatrack.serviciologistica.dtos.camiones.RequestCreacionCamion;
import org.bson.types.ObjectId;

public interface CamionService {
  CamionDto obtenerCamion(ObjectId id);
  void crearCamion(RequestCreacionCamion camion);
  void modificarCamion(ObjectId id, CamionDto camionDto);
  void eliminarCamion(ObjectId id);
}
