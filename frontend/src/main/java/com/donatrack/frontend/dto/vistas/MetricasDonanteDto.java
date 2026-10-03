package com.donatrack.frontend.dto.vistas;

import java.util.HashMap;
import java.util.Map;

public record MetricasDonanteDto(
        long totalDonaciones,
        long totalOrganizacionesAyudadas,
        int posicionRanking,
        Map<String, Long> donacionesPorPeriodo
) {
    public MetricasDonanteDto {
        donacionesPorPeriodo = donacionesPorPeriodo != null ? new HashMap<>(donacionesPorPeriodo) : new HashMap<>();
    }

    @Override
    public Map<String, Long> donacionesPorPeriodo() {
        return new HashMap<>(donacionesPorPeriodo);
    }
}
