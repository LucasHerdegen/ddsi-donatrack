package com.donatrack.scriptcamiones.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PuntoDto(double latitud, double longitud) {
}

