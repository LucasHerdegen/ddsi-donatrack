package com.donatrack.servicioincentivos.dto;

public record CategoriaDonanteResponse(
    String nombre,
    boolean actual,
    boolean alcanzada
) {
  public CategoriaDonanteResponse(String nombre, boolean actual) {
    this(nombre, actual, actual);
  }
}
