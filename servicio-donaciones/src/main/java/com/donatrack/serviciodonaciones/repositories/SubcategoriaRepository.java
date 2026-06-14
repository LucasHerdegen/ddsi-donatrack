package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;

public interface SubcategoriaRepository
{
  Subcategoria getSubcategoria(Long id);
  Subcategoria getSubcategoria(String nombre);
}
