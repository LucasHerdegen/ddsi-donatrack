package com.donatrack.servicionotificaciones.dto.errors;

import java.time.Instant;

public record ErrorResponse(String error, String mensaje, Instant instante) {
}
