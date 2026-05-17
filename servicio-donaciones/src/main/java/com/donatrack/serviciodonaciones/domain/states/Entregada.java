package com.donatrack.serviciodonaciones.domain.states;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.dtos.StatePayload;

public class Entregada extends EstadoDonacion
{
  public Entregada()
  {
    super("Entregada");
  }
}
