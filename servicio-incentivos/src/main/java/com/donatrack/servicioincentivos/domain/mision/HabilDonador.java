package com.donatrack.servicioincentivos.domain.mision;

import static com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion.ENTREGADA;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.dto.CompletitudMision;
import lombok.Getter;
import java.util.Comparator;
import java.util.List;

@Getter

public class HabilDonador implements TipoMision {

  public int estadoActual(Donante donante) {

    return donante.getDonaciones().stream()
        .mapToInt(Donacion::getCantidadItems)
        .max()
        .orElse(0);
  }

  public boolean estaCompletada(Donante donante, Donacion donacion, int cantidad){
    return donacion.getCantidadItems() >= cantidad;
  }
}
