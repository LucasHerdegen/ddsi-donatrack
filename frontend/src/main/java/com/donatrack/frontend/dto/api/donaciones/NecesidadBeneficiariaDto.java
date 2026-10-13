package com.donatrack.frontend.dto.api.donaciones;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NecesidadBeneficiariaDto(
    Long id,
    String nombre,
    String descripcion,
    int cantidadSolicitada,
    int cantidadRecibida,
    boolean esRecurrente,
    boolean esUrgente,
    LocalDate fecha
) {
}
