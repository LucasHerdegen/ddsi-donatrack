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

  @NotNull(message = "Elegí la provincia")
  private Provincia provincia;

  @NotBlank(message = "Ingresá la ciudad o localidad")
  private String ciudad;

  @NotBlank(message = "Ingresá el barrio")
  private String barrio;

  @NotBlank(message = "Ingresá la calle")
  private String calle;

  @NotBlank(message = "Ingresá la altura")
  private String altura;

  @NotNull(message = "Ubicá la dirección en el mapa para poder guardarla")
  private Double latitud;

  @NotNull(message = "Ubicá la dirección en el mapa para poder guardarla")
  private Double longitud;
}
