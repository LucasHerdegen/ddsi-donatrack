package com.donatrack.servicioincentivos.domain.mision;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.dto.CompletitudMision;
import lombok.Getter;
import java.util.List;

@Getter

public class Racha extends Mision {
  private int mesesRacha;
  // private int objetivo;
  // private LocalDate vencimiento;

  public Racha(Long id, String nombre, String descripcion, Insignia insignia, int mesesRacha) {
    super(id, nombre, descripcion, insignia);
    this.mesesRacha = mesesRacha;
  }
  public CompletitudMision estadoActual(Donante donante) {
    return new CompletitudMision(nombre, mesesRacha, donante.mesesEnRacha );
  }

  public long cantidadcompletada(Donante donante) {
    return donante.mesesEnRacha;
  }

  public boolean estaCompletada(Donante donante) {
    return this.mesesRacha < donante.mesesEnRacha;
  }
}
