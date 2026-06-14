package com.donatrack.servicioincentivos.dto;

import java.util.List;

public record RankingResponse(
    int anio,
    int mes,
    List<DonanteRankingItemResponse> donantes
) {
  public RankingResponse {
    donantes = List.copyOf(donantes);
  }
}
