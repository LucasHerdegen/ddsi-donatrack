package com.donatrack.serviciologistica.mappers;

import com.donatrack.serviciologistica.config.Deposito;
import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.dtos.camiones.TruckDto;
import com.donatrack.serviciologistica.dtos.delivery.DeliveryDto;
import com.donatrack.serviciologistica.dtos.delivery.TimeWindowDto;
import com.donatrack.serviciologistica.dtos.delivery.WarehouseDto;
import com.donatrack.serviciologistica.dtos.rutas.PlanRouteRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class RoutingRequestMapper {

  public PlanRouteRequest crearRequest(String requestId, List<Entrega> entregas, List<Camion> camiones)
  {
    TimeWindowDto timeWindow = new TimeWindowDto("2025-09-21T09:00:00Z", "2025-09-21T18:00:00Z");
    WarehouseDto warehouse = new WarehouseDto(
        Deposito.LATITUD,
        Deposito.LONGITUD,
        Deposito.DIRECCION
    );
    List<DeliveryDto> deliveryDtos = entregas.stream()
        .map(e -> new DeliveryDto(
            e.getCodigo(),
            e.getLatitud(),
            e.getLongitud(),
            e.getDestino(),
            e.getPesoKg(),
            e.getVolumenM3()
        )).collect(Collectors.toList());
    List<TruckDto> truckDtos = camiones.stream()
        .map(c -> new TruckDto(
            c.getPatente(),
            c.getCapacidadCarga(),
            c.getVolumen()
        )).collect(Collectors.toList());
    return new PlanRouteRequest(requestId, timeWindow, warehouse, deliveryDtos, truckDtos);
  }
}
