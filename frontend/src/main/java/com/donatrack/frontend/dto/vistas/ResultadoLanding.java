package com.donatrack.frontend.dto.vistas;

import java.util.List;

public record ResultadoLanding(
    List<DonacionDestacadaDto> destacadas,
    List<DonacionDestacadaDto> fotos,
    List<MarcadorDto> marcadores,
    boolean datosDeEjemplo
) {
  public ResultadoLanding {
    destacadas = List.copyOf(destacadas);
    fotos = List.copyOf(fotos);
    marcadores = List.copyOf(marcadores);
  }
}
