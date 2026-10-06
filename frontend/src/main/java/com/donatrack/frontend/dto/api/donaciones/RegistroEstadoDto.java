package com.donatrack.frontend.dto.api.donaciones;

import java.time.LocalDateTime;

public record RegistroEstadoDto(
    String nombre,
    LocalDateTime fecha
) {
}
