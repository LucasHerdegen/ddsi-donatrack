package com.donatrack.serviciologistica.dtos.rutas;

import java.time.LocalDate;
import java.util.List;

public record RutaChoferDto(
    String entregaDiariaId,
    String camionId,
    String patente,
    LocalDate fechaEntrega,
    int duracion,
    int distancia,
    boolean tieneEntregasPendientes,
    List<ParadaChoferDto> paradas
) {
  public RutaChoferDto {
    paradas = paradas != null ? List.copyOf(paradas) : List.of();
  }
}
