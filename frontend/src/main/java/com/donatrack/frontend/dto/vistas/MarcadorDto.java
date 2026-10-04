package com.donatrack.frontend.dto.vistas;

import java.util.List;

public record MarcadorDto(
    String entidad,
    double latitud,
    double longitud,
    List<DonacionDestacadaDto> donaciones
) {
  public MarcadorDto {
    donaciones = List.copyOf(donaciones);
  }
}
