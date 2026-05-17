package com.donatrack.serviciodonaciones.domain.states;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.dtos.StatePayload;

public class ListaParaEntregar extends EstadoDonacion
{
  public ListaParaEntregar()
  {
    super("ListaParaEntregar");
  }

  @Override
  public void despachar(DonacionSegmentada donacionSegmentada)
  {
    donacionSegmentada.setEstado(new EnTraslado());
  }
}
