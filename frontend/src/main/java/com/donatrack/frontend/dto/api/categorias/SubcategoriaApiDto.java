package com.donatrack.frontend.dto.api.categorias;

import com.donatrack.frontend.dto.vistas.CategoriaDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SubcategoriaApiDto(
    Long id,
    String nombre,
    CategoriaDto categoria,
    String unidadMedida) {

  public SubcategoriaApiDto(Long id, String nombre, CategoriaDto categoria) {
    this(id, nombre, categoria, "unidades");
  }
}
