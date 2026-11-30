package com.donatrack.frontend.dto.api.donaciones;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UbicacionDto(
    double latitud,
    double longitud,
    String barrio
) {
}
