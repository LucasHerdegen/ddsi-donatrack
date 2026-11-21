package com.donatrack.frontend.dto.vistas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SubcategoriaDto(Long id, String nombre, CategoriaDto categoria) {
    public SubcategoriaDto(Long id, String nombre) {
        this(id, nombre, null);
    }
}
