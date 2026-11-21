package com.donatrack.frontend.dto.api.logistica;

import java.time.LocalDate;
import java.util.List;

public record RutaChoferApiDto(
    String entregaDiariaId,
    String camionId,
    String patente,
    LocalDate fechaEntrega,
    int duracion,
    int distancia,
    boolean tieneEntregasPendientes,
    List<ParadaChoferApiDto> paradas
) {
  public RutaChoferApiDto {
    paradas = paradas != null ? List.copyOf(paradas) : List.of();
  }
}
