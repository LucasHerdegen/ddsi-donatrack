package com.donatrack.serviciodonaciones.domain.states;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.exceptions.InvalidTransitionException;
import lombok.Getter;

import java.util.EnumMap;
import java.util.Map;

public class EstadoDonacion
{
  private final Map<TipoEstadoDonacion, EstadoDonacion> posiblesEstados;

  @Getter
  private final TipoEstadoDonacion tipoEstadoDonacion;

  public EstadoDonacion(TipoEstadoDonacion tipoEstadoDonacion)
  {
    this.posiblesEstados = new EnumMap<>(TipoEstadoDonacion.class);
    this.tipoEstadoDonacion = tipoEstadoDonacion;
  }

  public void pasarEstado(DonacionSegmentada donacionSegmentada, TipoEstadoDonacion tipoEstadoDonacion)
  {
    if (!this.posiblesEstados.containsKey(tipoEstadoDonacion))
      throw new InvalidTransitionException("Cannot transit from " + this.tipoEstadoDonacion + " to " + tipoEstadoDonacion);

    donacionSegmentada.setEstado(this.posiblesEstados.get(tipoEstadoDonacion));
  }

  public void agregarPosibleEstado(TipoEstadoDonacion tipoEstado, EstadoDonacion estado)
  {
    this.posiblesEstados.put(tipoEstado, estado);
  }
}
