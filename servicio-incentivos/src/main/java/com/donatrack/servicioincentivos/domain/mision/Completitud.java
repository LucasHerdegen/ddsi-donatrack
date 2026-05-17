package com.donatrack.servicioincentivos.domain.mision;

import com.donatrack.servicioincentivos.domain.donante.Donante;
import lombok.Getter;

@Getter
public class Completitud extends Mision{
  private int objetivoCategorias;

  public Completitud(String nombre, String descripcion, Insignia insignia, int objetivoCategorias) {
    super(nombre, descripcion, insignia);
    this.objetivoCategorias = objetivoCategorias;
  }

  public boolean estaCompletada(Donante donante) {
    //TODO
    return true;
  }
}
