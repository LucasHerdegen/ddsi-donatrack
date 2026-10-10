package com.donatrack.frontend.dto.vistas;

import java.time.LocalDate;

public record NecesidadDto(
        Long id,
        String nombre,
        String descripcion,
        int cantidadRecibida,
        boolean esUrgente,
        LocalDate fechaCreacion,
        SubcategoriDto subCategoria,
        boolean esRecurrente
) {

}
