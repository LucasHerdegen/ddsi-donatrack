package com.donatrack.servicioincentivos.domain.mision;

import com.donatrack.servicioincentivos.domain.donante.Donante;
import lombok.Getter;

@Getter
public class DonacionesExitosas extends Mision{
  private int objetivoDonaciones;

  public DonacionesExitosas(Long id, String nombre, String descripcion, Insignia insignia, int objetivoDonaciones) {
    super(id, nombre, descripcion, insignia);
    this.objetivoDonaciones = objetivoDonaciones;
  }

  public boolean estaCompletada(Donante donante){
    //TODO
    return true;
  }
}
