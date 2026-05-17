package com.donatrack.servicioincentivos.domain.mision;

import com.donatrack.servicioincentivos.domain.donante.Donante;
import lombok.Getter;

@Getter
public class Completitud extends Mision{
  private int objetivoCategorias;

  public Completitud(Long id, String nombre, String descripcion, Insignia insignia, int objetivoCategorias) {
    super(id, nombre, descripcion, insignia);
    this.objetivoCategorias = objetivoCategorias;
  }

  public boolean estaCompletada(Donante donante) {
    //TODO
    return true;
  }
}
