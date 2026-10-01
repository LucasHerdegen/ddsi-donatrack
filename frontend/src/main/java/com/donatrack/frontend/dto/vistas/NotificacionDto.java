package com.donatrack.frontend.dto.vistas;

public record NotificacionDto(
    Long id,
    String titulo,
    String mensaje,
    String tiempo,
    boolean leida,
    String tipo // "MISION", "DONACION", "INFO"
) {}
