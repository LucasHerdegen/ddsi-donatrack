package com.donatrack.serviciologistica.dtos.coordenadas;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CoordenadaMensajeDto
{
  private Long camionId;
  private double latitud;
  private double longitud;
}
