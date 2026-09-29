package com.donatrack.frontend.forms;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UbicacionForm {

  @NotBlank(message = "Ingresá el barrio")
  private String barrio;

  @NotNull(message = "Marcá la ubicación en el mapa")
  private Double latitud;

  @NotNull(message = "Marcá la ubicación en el mapa")
  private Double longitud;
}
