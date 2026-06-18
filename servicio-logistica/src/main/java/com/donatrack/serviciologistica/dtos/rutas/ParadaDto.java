package com.donatrack.serviciologistica.dtos.rutas;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.time.OffsetDateTime;

@SuppressFBWarnings("EI_EXPOSE_REP")
public record ParadaDto(
    int stopNumber,
    String deliveryCode,
    OffsetDateTime estimatedArrivalTime
) {
}
