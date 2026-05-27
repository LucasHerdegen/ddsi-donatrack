package com.donatrack.servicioincentivos.dto;

import java.util.List;

public record Top3Request(
    int anio,
    int mes,
    List<DonanteRankingItemResponse> top3
) {
  public Top3Request {
    top3 = List.copyOf(top3);
  }
}
