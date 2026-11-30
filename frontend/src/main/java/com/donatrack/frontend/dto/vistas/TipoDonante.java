package com.donatrack.frontend.dto.vistas;

public enum TipoDonante {
  PERSONA("Persona Física"),
  GUBERNAMENTAL("Gubernamental"),
  ONG("ONG"),
  EMPRESA("Empresa"),
  INSTITUCION("Institución");

  private final String etiqueta;

  TipoDonante(String etiqueta) {
    this.etiqueta = etiqueta;
  }

  public String getEtiqueta() {
    return etiqueta;
  }
}
