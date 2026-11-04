package com.donatrack.scriptcamiones.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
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

