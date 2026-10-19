package com.donatrack.frontend.dto.vistas;

import java.util.List;

public record PaginaDonacionesFiltradasDto(
    List<DonacionFiltroDto> donaciones,
    int currentPage,
    int totalPages,
    long totalElements,
    int size
) {

  public PaginaDonacionesFiltradasDto {
    donaciones = List.copyOf(donaciones == null ? List.of() : donaciones);
  }
}
