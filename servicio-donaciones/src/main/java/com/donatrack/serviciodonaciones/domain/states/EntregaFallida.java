package com.donatrack.serviciodonaciones.domain.states;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;

public class EntregaFallida extends EstadoDonacion
{
  public EntregaFallida()
  {
    super("EntregaFallida");
  }
  @Override
  public void asignar(DonacionSegmentada donacionSegmentada)
  {
    donacionSegmentada.setEstado(new AsignacionRealizada());
  }

  @Override
  public void marcarVencida(DonacionSegmentada donacionSegmentada)
  {
    donacionSegmentada.setEstado(new Vencida());
  }
}
