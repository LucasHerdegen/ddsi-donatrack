package com.donatrack.frontend.dto.api.donaciones;

import java.util.List;

public record PaginaDeDonaciones(List<DonacionSegmentadaDto> content) {

  public PaginaDeDonaciones {
    content = List.copyOf(content == null ? List.of() : content);
  }
}
