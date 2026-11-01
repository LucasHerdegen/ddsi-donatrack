package com.donatrack.servicioincentivos.domain.mision;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.dto.CompletitudMision;
import lombok.Getter;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Getter

public class Racha implements TipoMision  {

  public int estadoActual(Donante donante) {
    if (donante.getInicioRacha() == null) {
      return 0;
    }
    LocalDate fechaActual = LocalDate.now();
    return (int) ChronoUnit.MONTHS.between(donante.getInicioRacha(), fechaActual);
  }
  public boolean estaCompletada(Donante donante, Donacion donacion, int cantidad ) {
      return cantidad <= this.estadoActual(donante);
  }
}
