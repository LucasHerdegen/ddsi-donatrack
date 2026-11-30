package com.donatrack.serviciologistica.domain.entregas.estados;

import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.exceptions.InvalidTransitionException;
import jakarta.persistence.Transient;
import lombok.Getter;

import java.util.EnumMap;
import java.util.Map;

public class Estado
{
  @Getter
  private final TipoEstado tipoEstado;

  @Transient
  private final Map<TipoEstado, Estado> posiblesEstados;

  public Estado(TipoEstado tipoEstado)
  {
    this.tipoEstado = tipoEstado;
    this.posiblesEstados = new EnumMap<>(TipoEstado.class);
  }

  public void pasarSiguienteEstado(Entrega entrega, TipoEstado tipoEstado) {
    if (!this.posiblesEstados.containsKey(tipoEstado)) {
      String estadoActual = this.tipoEstado != null
          ? this.tipoEstado.etiquetaLegible()
          : "Sin estado";
      String estadoDestino = tipoEstado != null
          ? tipoEstado.etiquetaLegible()
          : "Desconocido";
      throw new InvalidTransitionException(
          "No se puede cambiar el estado de la entrega de «"
              + estadoActual
              + "» a «"
              + estadoDestino
              + "».");
    }

    entrega.setEstado(this.posiblesEstados.get(tipoEstado));
  }

  public void agregarPosibleEstado(TipoEstado tipoEstado, Estado estado)
  {
    this.posiblesEstados.put(tipoEstado, estado);
  }
}
