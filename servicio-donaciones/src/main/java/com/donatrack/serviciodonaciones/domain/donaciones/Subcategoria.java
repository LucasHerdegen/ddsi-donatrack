package com.donatrack.serviciodonaciones.domain.donaciones;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class Subcategoria {
  private final String nombre;
  private final Categoria categoria;
}
