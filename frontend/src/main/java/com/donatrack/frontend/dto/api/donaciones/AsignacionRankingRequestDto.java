package com.donatrack.frontend.dto.api.donaciones;

public record AsignacionRankingRequestDto(
    Long donacionId,
    Long necesidadMaterialId
) {
}
