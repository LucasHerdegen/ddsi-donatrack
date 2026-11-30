package com.donatrack.frontend.forms;

import lombok.Getter;

@Getter
public enum TipoOrganizacion {

  GUBERNAMENTAL("Organismo gubernamental"),
  ONG("ONG"),
  EMPRESA("Empresa"),
  INSTITUCION("Institución");

  private final String etiqueta;

  TipoOrganizacion(String etiqueta) {
    this.etiqueta = etiqueta;
  }
}
