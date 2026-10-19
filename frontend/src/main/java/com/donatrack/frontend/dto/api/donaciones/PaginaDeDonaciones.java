package com.donatrack.frontend.dto.api.donaciones;

import java.util.List;

public record PaginaDeDonaciones(
    List<DonacionSegmentadaDto> content,
    Integer totalPages,
    Long totalElements,
    Integer number,
    Integer size,
    MetadatosPagina page
) {

  public record MetadatosPagina(
      Integer totalPages,
      Long totalElements,
      Integer number,
      Integer size
  ) {}

  public PaginaDeDonaciones {
    content = List.copyOf(content == null ? List.of() : content);
  }

  public PaginaDeDonaciones(List<DonacionSegmentadaDto> content) {
    this(content, null, null, null, null, null);
  }

  public int obtenerTotalPages(int tamanoPorDefecto) {
    if (totalPages != null && totalPages > 0) {
      return totalPages;
    }
    if (page != null && page.totalPages() != null && page.totalPages() > 0) {
      return page.totalPages();
    }
    long total = obtenerTotalElements();
    int tamano = tamanoPorDefecto > 0 ? tamanoPorDefecto : 10;
    return Math.max(1, (int) Math.ceil((double) total / tamano));
  }

  public long obtenerTotalElements() {
    if (totalElements != null && totalElements >= 0) {
      return totalElements;
    }
    if (page != null && page.totalElements() != null && page.totalElements() >= 0) {
      return page.totalElements();
    }
    return content.size();
  }
}
