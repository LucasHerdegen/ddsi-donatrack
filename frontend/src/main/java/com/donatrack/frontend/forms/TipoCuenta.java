package com.donatrack.frontend.forms;

import lombok.Getter;

@Getter
public enum TipoCuenta {

  PERSONA_DONANTE(
      "Persona donante",
      "Quiero donar bienes a título personal",
      "DONANTE"),

  DONANTE_JURIDICO(
      "Donante jurídico",
      "Represento a una empresa, ONG, institución u organismo que quiere donar",
      "DONANTE"),

  ENTIDAD_BENEFICIARIA(
      "Entidad beneficiaria",
      "Represento a una organización que recibe donaciones",
      "ENTIDAD_BENEFICIARIA");

  private final String etiqueta;
  private final String descripcion;
  private final String rol;

  TipoCuenta(String etiqueta, String descripcion, String rol) {
    this.etiqueta = etiqueta;
    this.descripcion = descripcion;
    this.rol = rol;
  }
}
