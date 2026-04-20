package com.donatrack.serviciodonaciones.models;

import java.util.List;

public class Categoria {
  private List<Subcategoria> subcategorias;

  public boolean pertenece(Subcategoria unaSubcategoria) {
    return this.subcategorias.contains(unaSubcategoria);
  }

  public void agregarSubcategoria(Subcategoria unaSubcategoria) {
    this.subcategorias.add(unaSubcategoria);
  }
}
