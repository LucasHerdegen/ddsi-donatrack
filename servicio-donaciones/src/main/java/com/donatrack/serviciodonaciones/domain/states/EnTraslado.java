package com.donatrack.serviciodonaciones.domain.states;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.dtos.StatePayload;

public class EnTraslado extends EstadoDonacion
{
  public EnTraslado()
  {
    super("EnTraslado");
  }

  @Override
  public void entregar(DonacionSegmentada donacionSegmentada)
  {
    donacionSegmentada.setEstado(new Entregada());
  }

  @Override
  public void registrarFalla(DonacionSegmentada donacionSegmentada, String justificacion)
  {
    donacionSegmentada.setJustificacion(justificacion);
    donacionSegmentada.setEstado(new EntregaFallida());
  }
}
