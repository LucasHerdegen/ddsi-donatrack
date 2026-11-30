package com.donatrack.serviciologistica.repositories;

import com.donatrack.serviciologistica.domain.transportes.Coordenada;
import org.bson.types.ObjectId;

import java.util.List;

public interface CoordenadaRepository
{
  void guardar(Coordenada coordenada);

  Coordenada getUltimaCoordenada(ObjectId camionId);

  List<Coordenada> getUltimasCoordenadas();
}
