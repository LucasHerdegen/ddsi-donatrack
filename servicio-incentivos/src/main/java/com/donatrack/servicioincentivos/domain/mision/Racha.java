package com.donatrack.servicioincentivos.domain.mision;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import lombok.Getter;

@Getter
public class Racha implements TipoMision {

  @Override
  public int estadoActual(Donante donante) {
    if (donante.getInicioRacha() == null) {
      return 0;
    }
    YearMonth inicio = YearMonth.from(donante.getInicioRacha());
    YearMonth fin = donante.getUltimoMesDonacion() != null
        ? YearMonth.from(donante.getUltimoMesDonacion())
        : YearMonth.now();
    if (fin.isBefore(inicio)) {
      return 0;
    }
    return (int) ChronoUnit.MONTHS.between(inicio, fin) + 1;
  }

  @Override
  public boolean estaCompletada(Donante donante, Donacion donacion, int cantidad) {
    return cantidad <= this.estadoActual(donante);
  }
}
