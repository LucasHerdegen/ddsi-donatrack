package com.donatrack.serviciologistica.domain.transportes;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class Coordenada
{
  private Long id;
  private Long camionId;
  private double latitud;
  private double longitud;
  private LocalDateTime timestamp;

  public Coordenada(Long camionId, double latitud, double longitud)
  {
    this.camionId = camionId;
    this.latitud = latitud;
    this.longitud = longitud;
    this.timestamp = LocalDateTime.now();
  }

}
