package com.donatrack.serviciologistica.dtos.webhook;

import com.donatrack.serviciologistica.dtos.delivery.DeliveryDto;
import com.donatrack.serviciologistica.dtos.rutas.RutaDto;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

@SuppressFBWarnings("EI_EXPOSE_REP")
public record RequestData(
    RutaDto[] routes,
    DeliveryDto[] unassignedDeliveries
) {

}
