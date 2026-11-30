package com.donatrack.serviciodonaciones.events;

public record BienAsignadoPayload(
    String descripcion,
    String magnitud,
    int cantidad) {
}
