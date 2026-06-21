package com.donatrack.serviciologistica.dtos.coordenadas;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class SeguimientoDto
{
  private Long entregaId;
  private Long camionId;
  private String patente;
  private Double latitud;
  private Double longitud;
  private LocalDateTime ultimaActualizacion;
}
