package com.donatrack.frontend.dto.vistas;

public record MisionDto(
    String titulo,
    String descripcion,
    int progresoActual,
    int meta,
    boolean completada
) {}
