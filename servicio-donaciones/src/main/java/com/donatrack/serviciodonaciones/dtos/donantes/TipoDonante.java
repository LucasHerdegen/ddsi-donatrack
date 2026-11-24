package com.donatrack.serviciodonaciones.dtos.donantes;

public enum TipoDonante {
  PERSONA,
  GUBERNAMENTAL,
  ONG,
  EMPRESA,
  INSTITUCION;

  public static TipoDonante desdeNombre(String nombre) {
    return nombre != null ? TipoDonante.valueOf(nombre) : null;
  }
}
