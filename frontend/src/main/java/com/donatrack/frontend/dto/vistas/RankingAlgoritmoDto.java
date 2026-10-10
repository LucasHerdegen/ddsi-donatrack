package com.donatrack.frontend.dto.vistas;

import java.util.List;

public record RankingAlgoritmoDto(
        String nombreAlgoritmo,
        List<NecesidadMaterialDto> necesidades
) {
    public RankingAlgoritmoDto {
        necesidades = necesidades == null ? List.of() : List.copyOf(necesidades);
    }

    @Override
    public List<NecesidadMaterialDto> necesidades() {
        return List.copyOf(necesidades);
    }
}
