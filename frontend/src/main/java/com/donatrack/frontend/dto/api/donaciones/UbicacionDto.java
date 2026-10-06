package com.donatrack.frontend.dto.api.donaciones;

public record UbicacionDto(
    double latitud,
    double longitud,
    String barrio
) {
}
