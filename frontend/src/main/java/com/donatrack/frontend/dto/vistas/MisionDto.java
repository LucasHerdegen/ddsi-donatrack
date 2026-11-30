package com.donatrack.frontend.dto.vistas;

public record MisionDto(
    String titulo,
    String descripcion,
    int progresoActual,
    int meta,
    boolean completada
) {
    public int porcentaje() {
        if (meta <= 0) {
            return 100;
        }
        return Math.min(100, Math.max(0, progresoActual * 100 / meta));
    }

    public int restante() {
        return Math.max(0, meta - progresoActual);
    }
}
