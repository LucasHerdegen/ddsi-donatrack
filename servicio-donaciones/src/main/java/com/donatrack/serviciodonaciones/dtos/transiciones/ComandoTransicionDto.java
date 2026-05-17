package com.donatrack.serviciodonaciones.dtos.transiciones;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class ComandoTransicionDto
{
  @NotBlank(message = "The action is required")
  private final ComandoTransicion accion;
  private final String justificacion;
}
