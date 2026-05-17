package com.donatrack.serviciodonaciones.domain.states;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.dtos.StatePayload;

public class EntregaFallida extends EstadoDonacion
{
  public EntregaFallida()
  {
    super("EntregaFallida");
  }
}
