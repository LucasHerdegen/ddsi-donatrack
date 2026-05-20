package com.donatrack.servicioincentivos.domain.mision;

import com.donatrack.servicioincentivos.domain.donante.Donante;
import lombok.Getter;

@Getter

public class Racha extends Mision {
  private int mesesRacha;
  // private int objetivo;
  // private LocalDate vencimiento;

  public Racha(Long id, String nombre, String descripcion, Insignia insignia, int mesesRacha) {
    super(id, nombre, descripcion, insignia);
    this.mesesRacha = mesesRacha;
  }

  public boolean estaCompletada(Donante donante) {
    return this.mesesRacha < donante.mesesEnRacha;
  }
}
