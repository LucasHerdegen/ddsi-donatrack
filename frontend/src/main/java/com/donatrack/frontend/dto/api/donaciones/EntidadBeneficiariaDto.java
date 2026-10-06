package com.donatrack.frontend.dto.api.donaciones;

public record EntidadBeneficiariaDto(
    Long id,
    String razonSocial,
    UbicacionDto ubicacion
) {
}
