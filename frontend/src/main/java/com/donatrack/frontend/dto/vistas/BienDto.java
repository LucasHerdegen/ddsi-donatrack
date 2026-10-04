package com.donatrack.frontend.dto.vistas;

import java.time.LocalDate;

public record BienDto(
        String descripcion,
        String foto,
        String magnitud,
        int cantidad,
        String subcategoria,
        boolean perecedero,
        boolean esNuevo,
        LocalDate fechaVencimiento
) {
}
