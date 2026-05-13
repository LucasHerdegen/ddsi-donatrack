package com.donatrack.servicioincentivos.domain.mision;

import com.donatrack.servicioincentivos.domain.donante.Donante;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Racha {
  private int mesesRacha;
  private int objetivo;
  private LocalDate vencimiento;

  public boolean estaCompletada(Donante donante){
    //TODO
    return true;
  }
}
