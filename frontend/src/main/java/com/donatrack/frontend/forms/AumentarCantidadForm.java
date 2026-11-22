package com.donatrack.frontend.forms;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AumentarCantidadForm {

  @NotNull(message = "Ingresá la nueva cantidad solicitada")
  @Min(value = 1, message = "La cantidad debe ser mayor a 0")
  private Integer cantidadSolicitada;
}
