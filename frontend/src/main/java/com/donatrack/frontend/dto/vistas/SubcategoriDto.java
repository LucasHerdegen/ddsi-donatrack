package com.donatrack.frontend.dto.vistas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SubcategoriDto(
    Long id,
    String nombre,
    CategoriaDto categoria,
    String unidadMedida) {

  public SubcategoriDto(Long id, String nombre) {
    this(id, nombre, null, "unidades");
  }

  public SubcategoriDto(Long id, String nombre, CategoriaDto categoria) {
    this(id, nombre, categoria, "unidades");
  }

  public SubcategoriDto(Long id, String nombre, String unidadMedida) {
    this(id, nombre, null, unidadMedida);
  }

  public String unidadMedidaSegura() {
    return (unidadMedida != null && !unidadMedida.isBlank()) ? unidadMedida : "unidades";
  }
}
