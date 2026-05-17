package com.donatrack.servicioincentivos.dto;

public record MetricasDonanteResponse(
    long totalDonaciones,
    long totalOrganizacionesAyudadas,
    int posicionRanking
) {}
