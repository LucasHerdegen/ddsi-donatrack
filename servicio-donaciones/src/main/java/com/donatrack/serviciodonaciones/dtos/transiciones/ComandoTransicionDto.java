package com.donatrack.serviciodonaciones.dtos.transiciones;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class ComandoTransicionDto
{
  @NotNull(message = "The action is required")
  private final ComandoTransicion accion;
  private final String justificacion;
  private final Long entidadBeneficiariaId;
}
