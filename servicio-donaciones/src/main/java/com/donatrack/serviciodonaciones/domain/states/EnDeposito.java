package com.donatrack.serviciodonaciones.domain.states;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;

public class EnDeposito extends EstadoDonacion
{
  public EnDeposito()
  {
    super("EnDeposito");
  }

  @Override
  public void pasarSiguienteEstado(DonacionSegmentada donacionSegmentada)
  {

  }
}
