package com.donatrack.frontend.dto.api.donaciones;

import java.time.LocalDate;

public record BienDto(
    String descripcion,
    String foto,
    LocalDate fechaVencimiento
) {
}
