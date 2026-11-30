package com.donatrack.servicioincentivos.domain.mision;

import static com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion.ENTREGADA;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import lombok.Getter;

@Getter
public class HabilDonador implements TipoMision {

  @Override
  public int estadoActual(Donante donante) {
    return donante.getDonaciones().stream()
        .filter(d -> d.getEstado() == ENTREGADA)
        .mapToInt(Donacion::getCantidadItems)
        .max()
        .orElse(0);
  }

  @Override
  public boolean estaCompletada(Donante donante, Donacion donacion, int cantidad) {
    return this.estadoActual(donante) >= cantidad;
  }
}
