package com.donatrack.servicioincentivos.domain.mision;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.Donante;

public interface TipoMision {


  boolean estaCompletada(Donante donante, Donacion donacion, int cantidad);
  int estadoActual(Donante donante);

}
