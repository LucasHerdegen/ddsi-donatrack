package com.donatrack.servicioincentivos.domain.mision;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.dto.CompletitudMision;
import lombok.Getter;
import java.time.LocalDate;
import java.util.List;

@Getter

public class Racha extends Mision {
  private int mesesRacha;

  public Racha(Long id, String nombre, String descripcion, Insignia insignia, int mesesRacha) {
    super(id, nombre, descripcion, insignia, null);
    this.mesesRacha = mesesRacha;

  }
  public CompletitudMision estadoActual(Donante donante) {
    return new CompletitudMision(nombre, mesesRacha, donante.getMesesEnRacha() );
  }
  public boolean estaCompletada(Donante donante, Donacion donacion ) {
      return this.mesesRacha < donante.getMesesEnRacha();
  }
}
