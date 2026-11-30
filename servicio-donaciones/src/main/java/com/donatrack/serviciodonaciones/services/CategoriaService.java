package com.donatrack.serviciodonaciones.services;

import com.donatrack.serviciodonaciones.dtos.categorias.CategoriaDto;
import com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto;
import java.util.List;

public interface CategoriaService {
    List<CategoriaDto> getCategorias();
    List<SubcategoriaDto> getSubcategoriasByCategoriaId(Long categoriaId);
    List<SubcategoriaDto> getTodasLasSubcategorias();
}
