package com.donatrack.frontend.dto.api.logistica;

import com.donatrack.frontend.dto.vistas.CamionDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PaginaDeCamiones(
    List<CamionDto> content,
    int totalPages,
    long totalElements,
    int size,
    int number
) {
    public PaginaDeCamiones {
        content = content == null ? List.of() : List.copyOf(content);
    }
}
