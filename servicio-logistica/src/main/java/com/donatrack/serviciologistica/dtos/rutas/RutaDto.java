package com.donatrack.serviciologistica.dtos.rutas;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.time.OffsetDateTime;
import java.util.List;

@SuppressFBWarnings("EI_EXPOSE_REP")
public record RutaDto(
    String truckId,
    String assignedRouteId,
    OffsetDateTime estimatedStartTime,
    OffsetDateTime estimatedEndTime,
    Double totalDistanceKm,
    int totalDurationMins,
    List<ParadaDto> stops
) {

}
