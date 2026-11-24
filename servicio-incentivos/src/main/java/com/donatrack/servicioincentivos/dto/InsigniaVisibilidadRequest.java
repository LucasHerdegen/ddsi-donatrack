package com.donatrack.servicioincentivos.dto;

import jakarta.validation.constraints.NotNull;

public record InsigniaVisibilidadRequest(
    @NotNull(message = "El campo visible es obligatorio")
    Boolean visible
) {
  public InsigniaVisibilidadRequest(boolean visible) {
    this(Boolean.valueOf(visible));
  }
}
