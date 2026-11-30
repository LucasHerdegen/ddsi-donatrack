package com.donatrack.frontend.dto.vistas;

import java.time.LocalDate;

public record InsigniaDto(
    String nombre,
    String descripcion,
    String urlIcono,
    boolean desbloqueada,
    LocalDate fecha,
    String urlPublicacion
) {
  public InsigniaDto(String nombre, String urlIcono, boolean desbloqueada) {
    this(nombre, null, urlIcono, desbloqueada, null, null);
  }

  public String urlPublicacionSegura() {
    if (urlPublicacion == null) {
      return null;
    }
    String trimmed = urlPublicacion.trim();
    if (trimmed.startsWith("https://") || trimmed.startsWith("http://")) {
      return trimmed;
    }
    return null;
  }
}
