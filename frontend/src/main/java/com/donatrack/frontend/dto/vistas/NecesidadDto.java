package com.donatrack.frontend.dto.vistas;

import lombok.Data;

import java.time.LocalDate;

public record NecesidadDto(
        Long id,
        String nombre,
        String descripcion,
        int cantidadRecibida,
        boolean esUrgente,
        LocalDate fechaCreacion,
        subcategoriaDto subCategoria,
        boolean esRecurrente
) {

}
