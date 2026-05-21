package com.donatrack.serviciodonaciones.domain.states;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;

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

  @Override
  public void marcarVencida(DonacionSegmentada donacionSegmentada)
  {
    donacionSegmentada.setEstado(new Vencida());
  }
}
