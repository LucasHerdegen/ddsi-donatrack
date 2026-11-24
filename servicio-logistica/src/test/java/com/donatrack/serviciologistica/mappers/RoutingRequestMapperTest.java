package com.donatrack.serviciologistica.mappers;

import static org.assertj.core.api.Assertions.assertThat;

import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.dtos.rutas.PlanRouteRequest;
import java.time.LocalDate;
import java.util.List;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RoutingRequestMapperTest {

  private RoutingRequestMapper mapper;

  @BeforeEach
  void setUp() {
    mapper = new RoutingRequestMapper();
  }

  @Test
  @DisplayName("Happy Path: crearRequest mapea fecha actual y campos de entregas y camiones")
  void crearRequest_MapeaCamposConFechaActual() {
    Entrega entrega = new Entrega(
        3L, 13L, List.of(), "Hospital Gandulfo", -34.76, -58.40, 30.0, 0.6, 19L);
    entrega.setCodigo("ENT-003-GANDULFO");

    ObjectId camionId = new ObjectId("6520a0000000000000000001");
    Camion camion = new Camion(camionId, 20.0, 3.0, 5000.0, "AB 123 CD");

    PlanRouteRequest request = mapper.crearRequest("req-123", List.of(entrega), List.of(camion));

    assertThat(request.requestId()).isEqualTo("req-123");
    LocalDate hoy = LocalDate.now();
    assertThat(request.timeWindow().start()).startsWith(hoy.toString());
    assertThat(request.timeWindow().end()).startsWith(hoy.toString());

    assertThat(request.deliveries()).hasSize(1);
    assertThat(request.deliveries().get(0).deliveryCode()).isEqualTo("ENT-003-GANDULFO");
    assertThat(request.deliveries().get(0).address()).isEqualTo("Hospital Gandulfo");

    assertThat(request.trucks()).hasSize(1);
    assertThat(request.trucks().get(0).truckId()).isEqualTo("AB 123 CD");
    assertThat(request.trucks().get(0).weightCapacityKg()).isEqualTo(5000.0);
  }
}
