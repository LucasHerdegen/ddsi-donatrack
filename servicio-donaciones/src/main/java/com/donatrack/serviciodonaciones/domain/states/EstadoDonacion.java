package com.donatrack.serviciodonaciones.domain.states;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.exceptions.InvalidTransitionException;
import lombok.Getter;
import lombok.Setter;

public abstract class EstadoDonacion
{
  @Getter
  @Setter
  private String nombre;

  public EstadoDonacion(String nombre)
  {
    this.nombre = nombre;
  }

  public void asignar(DonacionSegmentada donacionSegmentada, EntidadBeneficiaria entidadBeneficiaria)
  {
    throw new InvalidTransitionException("Cannot transit to this state");
  }

  public void marcarVencida(DonacionSegmentada donacionSegmentada)
  {
    throw new InvalidTransitionException("Cannot transit to this state");
  }

  public void preparar(DonacionSegmentada donacionSegmentada)
  {
    throw new InvalidTransitionException("Cannot transit to this state");
  }

  public void despachar(DonacionSegmentada donacionSegmentada)
  {
    throw new InvalidTransitionException("Cannot transit to this state");
  }

  public void entregar(DonacionSegmentada donacionSegmentada)
  {
    throw new InvalidTransitionException("Cannot transit to this state");
  }

  public void registrarFalla(DonacionSegmentada donacionSegmentada, String justificacion)
  {
    throw new InvalidTransitionException("Cannot transit to this state");
  }
}
