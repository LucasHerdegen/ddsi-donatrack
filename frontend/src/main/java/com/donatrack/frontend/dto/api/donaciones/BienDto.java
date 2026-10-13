package com.donatrack.frontend.dto.api.donaciones;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BienDto(
    String descripcion,
    String foto,
    LocalDate fechaVencimiento,
    Integer cantidad,
    String magnitud,
    Boolean perecedero,
    Boolean esNuevo
) {
  public BienDto(String descripcion, String foto, LocalDate fechaVencimiento) {
    this(descripcion, foto, fechaVencimiento, null, null, null, null);
  }
}
