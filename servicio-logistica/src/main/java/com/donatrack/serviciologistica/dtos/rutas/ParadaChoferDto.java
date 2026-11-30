package com.donatrack.serviciologistica.dtos.rutas;

import java.util.List;

public record ParadaChoferDto(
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
  public ParadaChoferDto {
    bienes = bienes != null ? List.copyOf(bienes) : List.of();
  }
}
