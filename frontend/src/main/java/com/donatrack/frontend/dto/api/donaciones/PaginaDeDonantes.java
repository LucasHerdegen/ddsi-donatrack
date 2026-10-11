package com.donatrack.frontend.dto.api.donaciones;

import com.donatrack.frontend.dto.vistas.DonanteDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PaginaDeDonantes(
    List<DonanteDto> content,
    int totalPages,
    long totalElements,
    int size,
    int number
) {
    public PaginaDeDonantes {
        content = content == null ? List.of() : List.copyOf(content);
    }
}
