package com.donatrack.frontend.dto.api.donaciones;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RegistroEstadoDto(
    String nombre,
    LocalDateTime fecha
) {
}
