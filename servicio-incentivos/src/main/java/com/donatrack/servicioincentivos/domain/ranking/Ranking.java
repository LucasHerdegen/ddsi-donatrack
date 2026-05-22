package com.donatrack.servicioincentivos.domain.ranking;

import java.util.List;
import lombok.Getter;

@Getter
public class Ranking {
  private int anio;
  private int mes;
  private List<RankingItem> items;

  public Ranking(int anio, int mes, List<RankingItem> items) {
    this.anio = anio;
    this.mes = mes;
    this.items = List.copyOf(items);
  }
}
