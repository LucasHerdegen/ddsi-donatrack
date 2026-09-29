package com.donatrack.frontend.dto.vistas;

import java.time.LocalDate;

public record DonacionDestacadaDto(
    String descripcion,
    String entidad,
    String foto,
    LocalDate fechaEntrega
) {

  public boolean tieneFoto() {
    return foto != null && !foto.isBlank();
  }
}
