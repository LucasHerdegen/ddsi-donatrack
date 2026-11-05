package com.donatrack.frontend.dto.vistas;

public record UbicacionCamionDto(
    String camionId,
    String patente,
    Double latitud,
    Double longitud) {

  public UbicacionCamionDto(String patente, Double latitud, Double longitud) {
    this(null, patente, latitud, longitud);
  }
}
