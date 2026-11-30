package com.donatrack.frontend.dto.api.logistica;

import java.util.List;

public record ParadaChoferApiDto(
    int numero,
    Long entregaId,
    String codigo,
    String destino,
    double latitud,
    double longitud,
    String estado,
    String motivoFalla,
    List<String> bienes
) {
  public ParadaChoferApiDto {
    bienes = bienes != null ? List.copyOf(bienes) : List.of();
  }
}
