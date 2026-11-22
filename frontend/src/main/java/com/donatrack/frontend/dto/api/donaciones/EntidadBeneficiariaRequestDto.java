package com.donatrack.frontend.dto.api.donaciones;

public record EntidadBeneficiariaRequestDto(
    Long id,
    String razonSocial,
    UbicacionDto ubicacion
) {
  public EntidadBeneficiariaRequestDto(String razonSocial, UbicacionDto ubicacion) {
    this(null, razonSocial, ubicacion);
  }
}
