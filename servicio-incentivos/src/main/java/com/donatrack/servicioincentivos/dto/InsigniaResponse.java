package com.donatrack.servicioincentivos.dto;

import java.time.LocalDate;

public record InsigniaResponse(
    String nombre,
    String descripcion,
    String foto,
    LocalDate fecha,
    String urlPublicacion
) {
  public InsigniaResponse(String nombre, String descripcion, String foto) {
    this(nombre, descripcion, foto, null, null);
  }
}
