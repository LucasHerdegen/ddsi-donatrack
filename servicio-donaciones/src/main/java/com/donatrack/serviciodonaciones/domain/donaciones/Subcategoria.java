package com.donatrack.serviciodonaciones.domain.donaciones;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class Subcategoria
{
  private Long id;
  private final String nombre;
  private final Categoria categoria;

  public Subcategoria(String nombre, Categoria categoria, Long id)
  {
    this.id = id;
    this.nombre = nombre;
    this.categoria = categoria;
  }
}
