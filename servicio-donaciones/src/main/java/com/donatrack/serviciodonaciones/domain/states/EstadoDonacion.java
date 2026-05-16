package com.donatrack.serviciodonaciones.domain.states;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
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


  public abstract void pasarSiguienteEstado(DonacionSegmentada donacionSegmentada);
}
