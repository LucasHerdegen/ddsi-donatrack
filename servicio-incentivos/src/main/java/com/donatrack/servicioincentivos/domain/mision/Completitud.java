package com.donatrack.servicioincentivos.domain.mision;

import com.donatrack.servicioincentivos.domain.donante.Donante;
import lombok.Getter;

@Getter
public class Completitud {
  private int objetivoCategorias;

  public boolean estaCompletada(Donante donante) {
    //TODO
    return true;
  }
}
