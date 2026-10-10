package com.donatrack.frontend.dto.vistas;

import java.time.LocalDate;

public record DonacionesAsignadasDto(
        Long id,
        String descripcion,
        String estado,
        LocalDate fechaIngreso,
        int cantidadItems
) { }
