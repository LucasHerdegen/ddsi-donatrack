package com.donatrack.servicioincentivos.domain.ranking;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RankingItem {
  private int posicion;
  private Long donanteId;
  private String nombre;
  private int misionesCompletadas;
}
