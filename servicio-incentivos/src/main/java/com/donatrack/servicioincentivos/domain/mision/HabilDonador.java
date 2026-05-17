package com.donatrack.servicioincentivos.domain.mision;

import com.donatrack.servicioincentivos.domain.donante.Donante;
import lombok.Getter;

@Getter

public class HabilDonador extends Mision {
  private int objetivoBienes;
  public HabilDonador(Long id, String nombre, String descripcion, Insignia insignia, int objetivoBienes) {
    super(id, nombre, descripcion, insignia);
    this.objetivoBienes = objetivoBienes;
  }

  public boolean estaCompletada(Donante donante){
    //TODO
    return true;
  }
}
