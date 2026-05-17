package com.donatrack.servicioincentivos.dto;

public record InsigniaResponse(
    String nombre,
    String descripcion,
    String foto,
    boolean visible
) {}
