package com.donatrack.serviciologistica.services;

import com.donatrack.serviciologistica.dtos.camiones.CamionDto;
import com.donatrack.serviciologistica.dtos.camiones.CamionQuery;
import com.donatrack.serviciologistica.dtos.camiones.RequestCreacionCamion;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CamionService {
  CamionDto obtenerCamion(ObjectId id);
  void crearCamion(RequestCreacionCamion camion);
  void modificarCamion(ObjectId id, CamionDto camionDto);
  void eliminarCamion(ObjectId id);

  List<CamionDto> obtenerCamiones();
  Page<CamionDto> obtenerCamiones(CamionQuery query);
  Page<CamionDto> obtenerCamiones(Pageable pageable);
  Page<CamionDto> obtenerCamiones(CamionQuery query, Pageable pageable);
}
