package com.donatrack.frontend.dto.api.donaciones;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BatchJobResultDto(
    String nombreJob,
    LocalDateTime fechaInicio,
    LocalDateTime fechaFin,
    int elementosProcesados,
    int errores,
    boolean exitoso,
    String mensaje) {
}
