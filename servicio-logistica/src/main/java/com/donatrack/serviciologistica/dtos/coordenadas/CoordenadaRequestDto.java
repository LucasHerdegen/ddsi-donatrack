package com.donatrack.serviciologistica.dtos.coordenadas;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CoordenadaRequestDto
{
  private double latitud;
  private double longitud;
}
