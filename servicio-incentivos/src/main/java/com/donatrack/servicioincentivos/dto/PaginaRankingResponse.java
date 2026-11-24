package com.donatrack.servicioincentivos.dto;

import java.util.List;
import org.springframework.data.domain.Page;

public record PaginaRankingResponse(
    List<DonanteRankingItemResponse> content,
    int number,
    int size,
    long totalElements,
    int totalPages
) {
  public PaginaRankingResponse {
    content = content != null ? List.copyOf(content) : List.of();
  }

  public static PaginaRankingResponse desde(Page<DonanteRankingItemResponse> page) {
    if (page == null) {
      return new PaginaRankingResponse(List.of(), 0, 10, 0L, 0);
    }
    return new PaginaRankingResponse(
        page.getContent(),
        page.getNumber(),
        page.getSize(),
        page.getTotalElements(),
        page.getTotalPages());
  }
}
