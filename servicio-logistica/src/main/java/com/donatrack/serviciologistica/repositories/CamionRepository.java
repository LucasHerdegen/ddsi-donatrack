package com.donatrack.serviciologistica.repositories;

import com.donatrack.serviciologistica.domain.transportes.Camion;

import org.bson.types.ObjectId;

import java.util.List;

public interface CamionRepository {
  List<Camion> getCamionesDisponibles();
  Camion getCamionPorId(ObjectId id);
  void guardarCamion(Camion camion);
  void eliminarCamion(Camion camion);

    List<Camion> getCamiones();
}
