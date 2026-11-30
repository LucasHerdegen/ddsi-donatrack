package com.donatrack.serviciologistica.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.donatrack.serviciologistica.services.implem.EstadoRutasServiceImplem;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EstadoRutasServiceTest {

  private EstadoRutasServiceImplem estadoRutasService;

  @BeforeEach
  void setUp() {
    estadoRutasService = new EstadoRutasServiceImplem();
  }

  @Test
  void registrarSolicitud_GuardaElEstadoCorrectamente() {
    estadoRutasService.registrarSolicitud("REQ-123", "PENDING");

    String estado = estadoRutasService.obtenerEstado("REQ-123");
    assertEquals("PENDING", estado);
  }

  @Test
  void actualizarEstado_SiElRequestExiste_LoActualiza() {
    estadoRutasService.registrarSolicitud("REQ-123", "PENDING");
    estadoRutasService.actualizarEstado("REQ-123", "COMPLETED");

    String estado = estadoRutasService.obtenerEstado("REQ-123");
    assertEquals("COMPLETED", estado);
  }

  @Test
  void actualizarEstado_SiElRequestNoExiste_NoHaceNadaYDevuelveNull() {
    estadoRutasService.actualizarEstado("REQ-INVENTADO", "COMPLETED");

    String estado = estadoRutasService.obtenerEstado("REQ-INVENTADO");
    assertNull(estado);
  }

  @Test
  void registrarSolicitud_ConEntregasPendientes_LasRetieneHastaQueFinalice() {
    estadoRutasService.registrarSolicitud("REQ-1", "PENDING", List.of(4L, 21L));

    assertThat(estadoRutasService.obtenerEntregasEnPlanificacionPendiente())
        .containsExactlyInAnyOrder(4L, 21L);

    estadoRutasService.actualizarEstado("REQ-1", "COMPLETED");

    assertThat(estadoRutasService.obtenerEntregasEnPlanificacionPendiente()).isEmpty();
  }

  @Test
  void actualizarEstado_CuandoFalla_LiberaEntregasParaReplanificar() {
    estadoRutasService.registrarSolicitud("REQ-2", "PENDING", List.of(30L));
    estadoRutasService.actualizarEstado("REQ-2", "FAILED");

    assertThat(estadoRutasService.obtenerEntregasEnPlanificacionPendiente()).isEmpty();
  }
}