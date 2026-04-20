package com.donatrack.serviciodonaciones.models;

import java.util.ArrayList;
import java.util.List;

public class Categoria {
  private final List<Subcategoria> subcategorias = new ArrayList<>();

  public boolean pertenece(Subcategoria unaSubcategoria) {
    return this.subcategorias.contains(unaSubcategoria);
  }

  public void agregarSubcategoria(Subcategoria unaSubcategoria) {
    this.subcategorias.add(unaSubcategoria);
  }
}
