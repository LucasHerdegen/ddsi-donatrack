package com.donatrack.frontend.dto.vistas;

import java.util.Map;

public record MetricasDonanteDto(
        long totalDonaciones,
        long totalOrganizacionesAyudadas,
        int posicionRanking,
        Map<String, Long> donacionesPorPeriodo
) {
}
