package com.donatrack.frontend.dto.api;

public record UbicacionDto(
    double latitud,
    double longitud,
    String barrio
) {
}
