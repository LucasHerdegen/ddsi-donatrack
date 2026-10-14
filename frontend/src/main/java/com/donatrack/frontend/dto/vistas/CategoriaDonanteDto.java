package com.donatrack.frontend.dto.vistas;

public record CategoriaDonanteDto(
    String nombre,
    String descripcion,
    boolean actual
) {
  public CategoriaDonanteDto(String nombre, String descripcion) {
    this(nombre, descripcion, false);
  }
}
