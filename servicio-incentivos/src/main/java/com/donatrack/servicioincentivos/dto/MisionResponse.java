package com.donatrack.servicioincentivos.dto;

public record MisionResponse(
    String nombre,
    String descripcion,
    int cantidadCompletada,
    int cantidadTotal,
    InsigniaResponse insignia
) {}
