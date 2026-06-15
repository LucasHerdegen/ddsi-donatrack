package com.donatrack.serviciologistica.repositories;

import com.donatrack.serviciologistica.domain.transportes.Coordenada;

import java.util.List;

public interface CoordenadaRepository
{
  void guardar(Coordenada coordenada);

  Coordenada getUltimaCoordenada(Long camionId);

  List<Coordenada> getUltimasCoordenadas();
}
