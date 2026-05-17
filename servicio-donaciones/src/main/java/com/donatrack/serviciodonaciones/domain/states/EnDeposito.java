package com.donatrack.serviciodonaciones.domain.states;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.dtos.StatePayload;

public class EnDeposito extends EstadoDonacion
{
  public EnDeposito()
  {
    super("EnDeposito");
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
