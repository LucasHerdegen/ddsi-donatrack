package com.donatrack.servicioincentivos.dto;

import java.util.List;

public record Top3Response(
    int anio,
    int mes,
    List<DonanteRankingItemResponse> top3
) {
  public Top3Response {
    top3 = List.copyOf(top3);
  }
}
