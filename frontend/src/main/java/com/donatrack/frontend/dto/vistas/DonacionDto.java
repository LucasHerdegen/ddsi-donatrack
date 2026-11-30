package com.donatrack.frontend.dto.vistas;

import java.util.List;

public record DonacionDto(
        Long donanteId,
        String descripcion,
        List<BienDto> bienes
) {
    public DonacionDto {
        bienes = bienes != null ? List.copyOf(bienes) : List.of();
    }

    @Override
    public List<BienDto> bienes() {
        return List.copyOf(bienes);
    }
}
