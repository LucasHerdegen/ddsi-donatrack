package com.donatrack.frontend.dto.vistas;

import java.time.LocalDate;

public record DonacionDestacadaDto(
    String descripcion,
    String entidad,
    String foto,
    LocalDate fechaEntrega,
    Double latitud,
    Double longitud
) {
  public boolean tieneFoto() {
    return foto != null && !foto.isBlank();
  }

  public boolean tieneUbicacion() {
    return latitud != null && longitud != null;
  }
}
