package com.donatrack.frontend.forms;

import java.util.Arrays;
import java.util.List;
import lombok.Getter;

@Getter
public enum TipoCuenta {

  PERSONA_DONANTE(
      "Persona donante",
      "Quiero donar bienes a título personal",
      "DONANTE",
      false),

  DONANTE_JURIDICO(
      "Donante jurídico",
      "Represento a una empresa, ONG, institución u organismo que quiere donar",
      "DONANTE",
      false),

  ENTIDAD_BENEFICIARIA(
      "Entidad beneficiaria",
      "Represento a una organización que recibe donaciones",
      "ENTIDAD_BENEFICIARIA",
      false),

  CHOFER(
      "Chofer",
      "Gestiona recorridos de reparto y reporta incidencias en entregas",
      "CHOFER",
      true);

  private final String etiqueta;
  private final String descripcion;
  private final String rol;
  private final boolean soloAdmin;

  TipoCuenta(String etiqueta, String descripcion, String rol, boolean soloAdmin) {
    this.etiqueta = etiqueta;
    this.descripcion = descripcion;
    this.rol = rol;
    this.soloAdmin = soloAdmin;
  }

  public static List<TipoCuenta> disponiblesPara(boolean esAdmin) {
    return Arrays.stream(values())
        .filter(tipo -> esAdmin || !tipo.soloAdmin)
        .toList();
  }
}
