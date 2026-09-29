package com.donatrack.frontend.forms;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RegistroEntidadForm {

  @NotBlank(message = "Ingresá la razón social de la entidad")
  private String razonSocial;

  @Valid
  private UbicacionForm ubicacion = new UbicacionForm();
}
