package com.donatrack.servicioincentivos.dto;

import java.util.Map;

public record MetricasDonanteResponse(
    long totalDonaciones,
    long totalOrganizacionesAyudadas,
    int posicionRanking,
    Map<String, Long> donacionesPorPeriodo
) {
  public MetricasDonanteResponse {
    donacionesPorPeriodo = Map.copyOf(donacionesPorPeriodo); //puesto por maven
  }
}
