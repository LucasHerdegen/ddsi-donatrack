package com.donatrack.serviciologistica.services;

import com.donatrack.serviciologistica.services.implem.EstadoRutasServiceImplem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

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
}