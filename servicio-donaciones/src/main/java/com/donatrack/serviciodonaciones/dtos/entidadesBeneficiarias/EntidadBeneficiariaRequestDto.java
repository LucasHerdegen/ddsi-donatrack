package com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias;

import com.donatrack.serviciodonaciones.dtos.donantes.UbicacionDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EntidadBeneficiariaRequestDto(
    Long id,
    Long usuarioId,
    @NotBlank(message = "La razón social es obligatoria")
    String razonSocial,
    @NotNull(message = "La ubicación es obligatoria")
    UbicacionDto ubicacion) {

  public EntidadBeneficiariaRequestDto(String razonSocial, UbicacionDto ubicacion) {
    this(null, null, razonSocial, ubicacion);
  }

  public EntidadBeneficiariaRequestDto(
      Long id,
      String razonSocial,
      UbicacionDto ubicacion) {
    this(id, null, razonSocial, ubicacion);
  }
}
