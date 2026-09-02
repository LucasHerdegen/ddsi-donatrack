package com.donatrack.serviciologistica.domain.entregas;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class Bien
{
  private String descripcion;
  private String foto;
  private String magnitud;
  private int cantidad;
}
