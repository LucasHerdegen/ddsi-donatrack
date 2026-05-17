package com.donatrack.servicioincentivos.dto;

public record MisionResponse(
    String nombre,
    String descripcion,
    boolean completada,
    boolean esActual,
    InsigniaResponse insignia
) {}
