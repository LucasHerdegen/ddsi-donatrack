package com.donatrack.serviciodonaciones.domain.donaciones;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class Categoria
{
  private Long id;
  private final String nombre;
}
