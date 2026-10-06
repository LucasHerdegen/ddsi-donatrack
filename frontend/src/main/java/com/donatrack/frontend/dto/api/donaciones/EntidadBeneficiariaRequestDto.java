package com.donatrack.frontend.dto.api.donaciones;

public record EntidadBeneficiariaRequestDto(
    String razonSocial,
    UbicacionDto ubicacion
) {
}
