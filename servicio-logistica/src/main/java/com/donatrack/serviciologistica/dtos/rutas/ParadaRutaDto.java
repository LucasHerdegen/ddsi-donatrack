package com.donatrack.serviciologistica.dtos.rutas;

public record ParadaRutaDto(
    int numero,
    String direccion,
    double latitud,
    double longitud
) {
}

