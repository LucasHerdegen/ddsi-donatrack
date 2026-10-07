package com.donatrack.frontend.dto.api.donaciones;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EntidadBeneficiariaDto(
    Long id,
    String razonSocial,
    UbicacionDto ubicacion
) {
}
