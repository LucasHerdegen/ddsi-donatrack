package com.donatrack.serviciodonaciones.domain.states;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;

public class EntregaFallida extends EstadoDonacion
{
  public EntregaFallida()
  {
    super("EntregaFallida");
  }
  @Override
  public void asignar(DonacionSegmentada donacionSegmentada, EntidadBeneficiaria entidadBeneficiaria)
  {
    donacionSegmentada.setEstado(new AsignacionRealizada());
    donacionSegmentada.setEntidadBeneficiaria(entidadBeneficiaria);
  }

  @Override
  public void marcarVencida(DonacionSegmentada donacionSegmentada)
  {
    donacionSegmentada.setEstado(new Vencida());
  }
}
