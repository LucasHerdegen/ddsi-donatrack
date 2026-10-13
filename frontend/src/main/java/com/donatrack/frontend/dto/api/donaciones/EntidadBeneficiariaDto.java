package com.donatrack.frontend.dto.api.donaciones;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EntidadBeneficiariaDto(
    Long id,
    String razonSocial,
    UbicacionDto ubicacion,
    List<NecesidadBeneficiariaDto> necesidades
) {
  public EntidadBeneficiariaDto {
    necesidades = List.copyOf(necesidades == null ? List.of() : necesidades);
  }

  public EntidadBeneficiariaDto(Long id, String razonSocial, UbicacionDto ubicacion) {
    this(id, razonSocial, ubicacion, List.of());
  }
}
