package com.donatrack.scriptcamiones.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ParadaRutaDto(
    int numero,
    String direccion,
    double latitud,
    double longitud
) {
}

