package com.donatrack.servicioincentivos.domain.mision;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.dto.CompletitudMision;
import lombok.Getter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
public class Completitud implements TipoMision{

  public int estadoActual(Donante donante) {
    return (int) donante.getDonaciones().stream()
        .map(Donacion::getCategoria)
        .distinct()
        .count();
  }

  public boolean estaCompletada(Donante donante, Donacion donacion,int cantidad) {
    return cantidad <= estadoActual(donante);
  }
}
