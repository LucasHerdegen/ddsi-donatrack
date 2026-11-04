package com.donatrack.serviciologistica.dtos.rutas;

import java.util.List;

public record RutaDiariaDto(
    String camionId,
    String patente,
    PuntoDto deposito,
    List<ParadaRutaDto> paradas
) {
  public RutaDiariaDto {
    paradas = paradas != null ? List.copyOf(paradas) : List.of();
  }
}

