package com.donatrack.servicioincentivos.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public record RankingResponse(
    int anio,
    int mes,
    @NotNull(message = "La lista de donantes es obligatoria")
    List<DonanteRankingItemResponse> donantes
) {
  public RankingResponse {
    donantes = donantes != null ? List.copyOf(donantes) : null;
  }
}
