package com.donatrack.servicioincentivos.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public record Top3Request(
    int anio,
    int mes,
    @NotNull(message = "La lista top3 es obligatoria")
    List<DonanteRankingItemResponse> top3
) {
  public Top3Request {
    top3 = top3 != null ? List.copyOf(top3) : null;
  }
}
