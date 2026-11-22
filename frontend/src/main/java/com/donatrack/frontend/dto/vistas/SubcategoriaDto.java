package com.donatrack.frontend.dto.vistas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SubcategoriaDto(
    Long id,
    String nombre,
    CategoriaDto categoria,
    String unidadMedida) {

  public SubcategoriaDto(Long id, String nombre) {
    this(id, nombre, (CategoriaDto) null, "unidades");
  }

  public SubcategoriaDto(Long id, String nombre, CategoriaDto categoria) {
    this(id, nombre, categoria, "unidades");
  }

  public SubcategoriaDto(Long id, String nombre, Long categoriaId) {
    this(
        id,
        nombre,
        categoriaId != null ? new CategoriaDto(categoriaId, null) : null,
        "unidades");
  }

  public SubcategoriaDto(Long id, String nombre, Long categoriaId, String categoriaNombre) {
    this(id, nombre, categoriaId, categoriaNombre, "unidades");
  }

  public SubcategoriaDto(
      Long id,
      String nombre,
      Long categoriaId,
      String categoriaNombre,
      String unidadMedida) {
    this(
        id,
        nombre,
        (categoriaId != null || categoriaNombre != null)
            ? new CategoriaDto(categoriaId, categoriaNombre)
            : null,
        unidadMedida);
  }

  public Long categoriaId() {
    return categoria != null ? categoria.id() : null;
  }

  public String categoriaNombre() {
    return categoria != null ? categoria.nombre() : null;
  }

  public String unidadMedidaSegura() {
    return (unidadMedida != null && !unidadMedida.isBlank()) ? unidadMedida : "unidades";
  }
}
