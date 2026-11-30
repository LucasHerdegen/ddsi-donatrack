package com.donatrack.serviciologistica.mappers;

import com.donatrack.serviciologistica.config.Deposito;
import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.dtos.camiones.TruckDto;
import com.donatrack.serviciologistica.dtos.delivery.DeliveryDto;
import com.donatrack.serviciologistica.dtos.delivery.TimeWindowDto;
import com.donatrack.serviciologistica.dtos.delivery.WarehouseDto;
import com.donatrack.serviciologistica.dtos.rutas.PlanRouteRequest;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class RoutingRequestMapper {

  public PlanRouteRequest crearRequest(
      String requestId, List<Entrega> entregas, List<Camion> camiones) {
    LocalDate hoy = LocalDate.now();
    TimeWindowDto timeWindow = new TimeWindowDto(hoy + "T09:00:00Z", hoy + "T18:00:00Z");
    WarehouseDto warehouse = new WarehouseDto(
        Deposito.LATITUD,
        Deposito.LONGITUD,
        Deposito.DIRECCION
    );
    List<DeliveryDto> deliveryDtos = entregas.stream()
        .map(e -> new DeliveryDto(
            e.getCodigo() != null && !e.getCodigo().isBlank()
                ? e.getCodigo()
                : String.valueOf(e.getId()),
            e.getLatitud(),
            e.getLongitud(),
            e.getDestino(),
            e.getPesoKg(),
            e.getVolumenM3()
        )).toList();
    List<TruckDto> truckDtos = camiones.stream()
        .map(c -> new TruckDto(
            c.getPatente() != null && !c.getPatente().isBlank()
                ? c.getPatente()
                : (c.getId() != null ? c.getId().toHexString() : ""),
            c.getCapacidadCarga(),
            c.getVolumen()
        )).toList();
    return new PlanRouteRequest(requestId, timeWindow, warehouse, deliveryDtos, truckDtos);
  }
}
