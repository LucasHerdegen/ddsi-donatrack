package com.donatrack.frontend.dto.vistas;

public record CategoriaDonanteDto(
    String nombre,
    String descripcion,
    boolean actual,
    boolean alcanzada
) {
  public CategoriaDonanteDto(String nombre, String descripcion, boolean actual) {
    this(nombre, descripcion, actual, actual);
  }

  public CategoriaDonanteDto(String nombre, String descripcion) {
    this(nombre, descripcion, false, false);
  }
}
