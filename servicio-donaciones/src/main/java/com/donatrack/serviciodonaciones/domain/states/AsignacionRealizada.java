package com.donatrack.serviciodonaciones.domain.states;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.dtos.StatePayload;

public class AsignacionRealizada extends EstadoDonacion
{
  public AsignacionRealizada()
  {
    super("AsignacionRealizada");
  }

  @Override
  public void preparar(DonacionSegmentada donacionSegmentada)
  {
    donacionSegmentada.setEstado(new ListaParaEntregar());
  }
}
