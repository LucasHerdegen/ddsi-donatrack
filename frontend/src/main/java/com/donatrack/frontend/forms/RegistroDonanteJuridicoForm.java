package com.donatrack.frontend.forms;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RegistroDonanteJuridicoForm {

  @NotBlank(message = "Ingresá la razón social")
  private String razonSocial;

  @NotBlank(message = "Ingresá el rubro")
  private String rubro;

  @NotNull(message = "Elegí el tipo de organización")
  private TipoOrganizacion tipoOrganizacion;

  @NotBlank(message = "Ingresá el nombre de la persona representante")
  private String nombreRepresentante;

  @NotBlank(message = "Ingresá el apellido de la persona representante")
  private String apellidoRepresentante;

  @Valid
  private UbicacionForm ubicacion = new UbicacionForm();
}
