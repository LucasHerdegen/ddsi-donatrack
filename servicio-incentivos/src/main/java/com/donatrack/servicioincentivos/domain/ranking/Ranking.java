package com.donatrack.servicioincentivos.domain.ranking;

import com.donatrack.servicioincentivos.domain.donante.Donante;
import java.time.LocalDate;
import java.util.List;
import lombok.Getter;

@Getter
public class Ranking {
  private List<Donante> donantes;
  private LocalDate fecha;

  public Ranking(List<Donante> donantes, LocalDate fecha) {

    this.donantes = List.copyOf(donantes);
    this.fecha = fecha;
  }

}
