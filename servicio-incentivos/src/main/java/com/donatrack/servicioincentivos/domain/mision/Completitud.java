package com.donatrack.servicioincentivos.domain.mision;

import static com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion.ENTREGADA;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import lombok.Getter;

@Getter
public class Completitud implements TipoMision {

  @Override
  public int estadoActual(Donante donante) {
    return (int) donante.getDonaciones().stream()
        .filter(d -> d.getEstado() == ENTREGADA && d.getCategoria() != null)
        .map(Donacion::getCategoria)
        .distinct()
        .count();
  }

  @Override
  public boolean estaCompletada(Donante donante, Donacion donacion, int cantidad) {
    return cantidad <= estadoActual(donante);
  }
}
