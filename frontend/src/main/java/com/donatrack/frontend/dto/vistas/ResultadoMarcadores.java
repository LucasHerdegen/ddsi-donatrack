package com.donatrack.frontend.dto.vistas;

import java.util.List;

public record ResultadoMarcadores(
    List<MarcadorDto> marcadores,
    boolean datosDeEjemplo
) {
  public ResultadoMarcadores {
    marcadores = List.copyOf(marcadores);
  }
}
