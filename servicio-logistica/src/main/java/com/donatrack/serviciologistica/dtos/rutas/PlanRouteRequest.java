package com.donatrack.serviciologistica.dtos.rutas;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.donatrack.serviciologistica.dtos.camiones.TruckDto;
import com.donatrack.serviciologistica.dtos.delivery.DeliveryDto;
import com.donatrack.serviciologistica.dtos.delivery.TimeWindowDto;
import com.donatrack.serviciologistica.dtos.delivery.WarehouseDto;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record PlanRouteRequest(
    String requestId,
    TimeWindowDto timeWindow,
    @JsonProperty("warehouse") @JsonAlias("warehouseDto") WarehouseDto warehouse,
    List<DeliveryDto> deliveries,
    List<TruckDto> trucks
) {
  public PlanRouteRequest {
    deliveries = deliveries != null ? new ArrayList<>(deliveries) : new ArrayList<>();
    trucks = trucks != null ? new ArrayList<>(trucks) : new ArrayList<>();
  }
  @Override
  public List<DeliveryDto> deliveries() {
    return Collections.unmodifiableList(this.deliveries);
  }
  @Override
  public List<TruckDto> trucks() {
    return Collections.unmodifiableList(this.trucks);
  }
}
