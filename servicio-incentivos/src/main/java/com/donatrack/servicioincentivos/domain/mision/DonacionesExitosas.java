package com.donatrack.servicioincentivos.domain.mision;

import com.donatrack.servicioincentivos.domain.donante.Donante;
import lombok.Getter;

@Getter
public class DonacionesExitosas {
  private int objetivoDonaciones;

  public boolean estaCompletada(Donante donante){
    //TODO
    return true;
  }
}
