package com.donatrack.frontend.dto.vistas;

import java.util.List;

public record ResultadoDonaciones(
    List<DonacionDestacadaDto> donaciones,
    boolean datosDeEjemplo
) {
  public ResultadoDonaciones {
    donaciones = List.copyOf(donaciones);
  }
}
