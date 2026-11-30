package com.donatrack.serviciologistica.repositories;

import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.dtos.camiones.CamionQuery;
import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CamionRepository {
  List<Camion> getCamionesDisponibles();
  Camion getCamionPorId(ObjectId id);
  Camion getCamionPorPatente(String patente);
  void guardarCamion(Camion camion);
  void eliminarCamion(Camion camion);

  List<Camion> getCamiones();
  Page<Camion> getCamiones(Pageable pageable);
  Page<Camion> getCamiones(CamionQuery query, Pageable pageable);
}
