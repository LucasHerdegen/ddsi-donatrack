package com.donatrack.serviciodonaciones.dtos.categorias;

public record SubcategoriaDto(
    Long id,
    String nombre,
    CategoriaDto categoria,
    String unidadMedida) {

  public SubcategoriaDto(Long id, String nombre, CategoriaDto categoria) {
    this(id, nombre, categoria, "unidades");
  }
}
