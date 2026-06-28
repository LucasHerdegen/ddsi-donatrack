package com.donatrack.serviciologistica.dtos.webhook;

import com.donatrack.serviciologistica.dtos.delivery.DeliveryDto;
import com.donatrack.serviciologistica.dtos.rutas.RutaDto;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;

@SuppressFBWarnings("EI_EXPOSE_REP")
public record RequestData(
    List<RutaDto> routes,
    List<DeliveryDto> unassignedDeliveries
) {

}
