package com.donatrack.serviciologistica.services;

import com.donatrack.serviciologistica.dtos.coordenadas.CoordenadaMensajeDto;

public interface CoordenadaService
{
  void publicar(CoordenadaMensajeDto mensaje);
}
