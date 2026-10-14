package com.donatrack.frontend.dto.vistas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SubcategoriaDto(Long id, String nombre, Long categoriaId, String categoriaNombre) {
    public SubcategoriaDto(Long id, String nombre, Long categoriaId) {
        this(id, nombre, categoriaId, null);
    }
}
