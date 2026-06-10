package com.donatrack.serviciologistica.domain.transportes;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class Camion
{
  private Long id;
  private double volumen;
  private double altura;
  private double capacidadCarga;
}
