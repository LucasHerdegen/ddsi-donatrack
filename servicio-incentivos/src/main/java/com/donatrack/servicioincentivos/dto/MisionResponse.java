package com.donatrack.servicioincentivos.dto;

public record MisionResponse(
    String nombre,
    String descripcion,
    int cantisdadCompletada,
    int cantidadTotal,
    InsigniaResponse insignia
) {}
