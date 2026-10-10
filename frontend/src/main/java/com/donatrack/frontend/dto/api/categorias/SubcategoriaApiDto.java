package com.donatrack.frontend.dto.api.categorias;

import com.donatrack.frontend.dto.vistas.CategoriaDto;

public record SubcategoriaApiDto(Long id, String nombre, CategoriaDto categoria) {
}
