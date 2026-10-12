package com.donatrack.frontend.dto.vistas;

import com.donatrack.frontend.dto.api.donaciones.DonacionSegmentadaDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RankingNecesidadesDto(
        Long id,
        DonacionSegmentadaDto donacion,
        List<NecesidadMaterialDto> necesidades
) {
    public RankingNecesidadesDto {
        necesidades = necesidades == null ? List.of() : List.copyOf(necesidades);
    }

    public RankingNecesidadesDto(Long id, List<NecesidadMaterialDto> necesidades) {
        this(id, null, necesidades);
    }

    public RankingNecesidadesDto(List<NecesidadMaterialDto> necesidades) {
        this(null, null, necesidades);
    }

    public String nombreAlgoritmo() {
        return id != null ? ("Ranking #" + id) : "Ranking";
    }

    @Override
    public List<NecesidadMaterialDto> necesidades() {
        return List.copyOf(necesidades);
    }
}
