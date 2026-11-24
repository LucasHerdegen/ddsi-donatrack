package com.donatrack.servicionotificaciones.service.outbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.servicionotificaciones.domain.OutboxNotificacion.EstadoOutbox;
import com.donatrack.servicionotificaciones.domain.OutboxNotificacion;
import com.donatrack.servicionotificaciones.domain.TipoContacto;
import com.donatrack.servicionotificaciones.exceptions.EnvioPermanenteException;
import com.donatrack.servicionotificaciones.repositories.OutboxNotificacionRepository;
import com.donatrack.servicionotificaciones.service.notificadores.NotificacionEstrategias;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class OutboxNotificacionDispatcherTest {

  private static final ZoneId ZONA_ARGENTINA = ZoneId.of("America/Argentina/Buenos_Aires");

  @Test
  @DisplayName("Si no hay notificaciones pendientes, el dispatcher no ejecuta acciones")
  void procesarOutbox_SinPendientes_NoEjecutaAcciones() {
    OutboxNotificacionRepository repo = mock(OutboxNotificacionRepository.class);
    when(repo.obtenerLotePendientesConLock(any(LocalDateTime.class), anyInt()))
        .thenReturn(List.of());

    NotificacionEstrategias estrategia = mock(NotificacionEstrategias.class);
    when(estrategia.obtenerRegistro()).thenReturn(TipoContacto.EMAIL);

    OutboxNotificacionDispatcher dispatcher =
        new OutboxNotificacionDispatcher(repo, List.of(estrategia));
    dispatcher.procesarOutbox();

    verify(repo, never()).save(any(OutboxNotificacion.class));
    verify(estrategia, never()).enviar(any(), any(), any());
  }

  @Test
  @DisplayName("Despacho exitoso actualiza el estado a ENVIADO")
  void procesarOutbox_EnvioExitoso_ActualizaEstadoAEnviado() {
    OutboxNotificacion outbox = new OutboxNotificacion(
        10L,
        TipoContacto.EMAIL,
        "usuario@donatrack.org",
        "Tu donación fue asignada.");
    outbox.setId(1L);

    OutboxNotificacionRepository repo = mock(OutboxNotificacionRepository.class);
    when(repo.obtenerLotePendientesConLock(any(LocalDateTime.class), anyInt()))
        .thenReturn(List.of(outbox));

    NotificacionEstrategias emailEstrategia = mock(NotificacionEstrategias.class);
    when(emailEstrategia.obtenerRegistro()).thenReturn(TipoContacto.EMAIL);

    OutboxNotificacionDispatcher dispatcher =
        new OutboxNotificacionDispatcher(repo, List.of(emailEstrategia));
    dispatcher.procesarOutbox();

    verify(emailEstrategia).enviar("usuario@donatrack.org", "Tu donación fue asignada.", 10L);

    ArgumentCaptor<OutboxNotificacion> captor =
        ArgumentCaptor.forClass(OutboxNotificacion.class);
    verify(repo).save(captor.capture());

    OutboxNotificacion guardado = captor.getValue();
    assertEquals(EstadoOutbox.ENVIADO, guardado.getEstado());
    assertNotNull(guardado.getFechaActualizacion());
  }

  @Test
  @DisplayName("Fallo temporal incrementa reintentos y calcula backoff exponencial")
  void procesarOutbox_FalloTemporal_IncrementaIntentosYProgramaReintento() {
    OutboxNotificacion outbox = new OutboxNotificacion(
        20L,
        TipoContacto.TELEFONO,
        "+541155551234",
        "Aviso de entrega");
    outbox.setId(2L);
    outbox.setIntentos(1);

    OutboxNotificacionRepository repo = mock(OutboxNotificacionRepository.class);
    when(repo.obtenerLotePendientesConLock(any(LocalDateTime.class), anyInt()))
        .thenReturn(List.of(outbox));

    NotificacionEstrategias smsEstrategia = mock(NotificacionEstrategias.class);
    when(smsEstrategia.obtenerRegistro()).thenReturn(TipoContacto.TELEFONO);
    doThrow(new RuntimeException("Timeout de red en Twilio"))
        .when(smsEstrategia).enviar(any(), any(), any());

    OutboxNotificacionDispatcher dispatcher =
        new OutboxNotificacionDispatcher(repo, List.of(smsEstrategia));
    dispatcher.procesarOutbox();

    ArgumentCaptor<OutboxNotificacion> captor =
        ArgumentCaptor.forClass(OutboxNotificacion.class);
    verify(repo).save(captor.capture());

    OutboxNotificacion guardado = captor.getValue();
    assertEquals(EstadoOutbox.PENDIENTE, guardado.getEstado());
    assertEquals(2, guardado.getIntentos());
    assertNotNull(guardado.getProximoIntento());
    assertTrue(
        guardado.getProximoIntento().isAfter(LocalDateTime.now(ZONA_ARGENTINA).minusSeconds(5)));
    assertEquals("Timeout de red en Twilio", guardado.getErrorDetalle());
  }

  @Test
  @DisplayName("Superar límite de reintentos marca el mensaje como FALLIDO")
  void procesarOutbox_SuperaLimiteIntentos_MarcaComoFallido() {
    OutboxNotificacion outbox = new OutboxNotificacion(
        30L,
        TipoContacto.WHATSAPP,
        "+541155554321",
        "Aviso de entrega");
    outbox.setId(3L);
    outbox.setIntentos(4);
    outbox.setMaxIntentos(5);

    OutboxNotificacionRepository repo = mock(OutboxNotificacionRepository.class);
    when(repo.obtenerLotePendientesConLock(any(LocalDateTime.class), anyInt()))
        .thenReturn(List.of(outbox));

    NotificacionEstrategias waEstrategia = mock(NotificacionEstrategias.class);
    when(waEstrategia.obtenerRegistro()).thenReturn(TipoContacto.WHATSAPP);
    doThrow(new RuntimeException("Cuenta de WhatsApp suspendida"))
        .when(waEstrategia).enviar(any(), any(), any());

    OutboxNotificacionDispatcher dispatcher =
        new OutboxNotificacionDispatcher(repo, List.of(waEstrategia));
    dispatcher.procesarOutbox();

    ArgumentCaptor<OutboxNotificacion> captor =
        ArgumentCaptor.forClass(OutboxNotificacion.class);
    verify(repo).save(captor.capture());

    OutboxNotificacion guardado = captor.getValue();
    assertEquals(EstadoOutbox.FALLIDO, guardado.getEstado());
    assertEquals(5, guardado.getIntentos());
    assertEquals("Cuenta de WhatsApp suspendida", guardado.getErrorDetalle());
  }

  @Test
  @DisplayName("Canal sin estrategia configurada pasa a estado FALLIDO inmediatamente")
  void procesarOutbox_SinEstrategia_MarcaComoFallido() {
    OutboxNotificacion outbox = new OutboxNotificacion(
        40L,
        TipoContacto.EMAIL,
        "test@example.com",
        "Sin estrategia");
    outbox.setId(4L);

    OutboxNotificacionRepository repo = mock(OutboxNotificacionRepository.class);
    when(repo.obtenerLotePendientesConLock(any(LocalDateTime.class), anyInt()))
        .thenReturn(List.of(outbox));

    OutboxNotificacionDispatcher dispatcher =
        new OutboxNotificacionDispatcher(repo, List.of());
    dispatcher.procesarOutbox();

    ArgumentCaptor<OutboxNotificacion> captor =
        ArgumentCaptor.forClass(OutboxNotificacion.class);
    verify(repo).save(captor.capture());

    OutboxNotificacion guardado = captor.getValue();
    assertEquals(EstadoOutbox.FALLIDO, guardado.getEstado());
  }

  @Test
  @DisplayName("Fallo permanente marca FALLIDO de inmediato sin programar reintentos")
  void procesarOutbox_FalloPermanente_MarcaFallidoInmediatamente() {
    OutboxNotificacion outbox = new OutboxNotificacion(
        41L,
        TipoContacto.EMAIL,
        "invalido@example.com",
        "Bienvenido");
    outbox.setId(5L);

    OutboxNotificacionRepository repo = mock(OutboxNotificacionRepository.class);
    when(repo.obtenerLotePendientesConLock(any(LocalDateTime.class), anyInt()))
        .thenReturn(List.of(outbox));

    NotificacionEstrategias emailEstrategia = mock(NotificacionEstrategias.class);
    when(emailEstrategia.obtenerRegistro()).thenReturn(TipoContacto.EMAIL);
    doThrow(new EnvioPermanenteException("Email no ASCII"))
        .when(emailEstrategia).enviar(any(), any(), any());

    OutboxNotificacionDispatcher dispatcher =
        new OutboxNotificacionDispatcher(repo, List.of(emailEstrategia));
    dispatcher.procesarOutbox();

    ArgumentCaptor<OutboxNotificacion> captor =
        ArgumentCaptor.forClass(OutboxNotificacion.class);
    verify(repo).save(captor.capture());

    OutboxNotificacion guardado = captor.getValue();
    assertEquals(EstadoOutbox.FALLIDO, guardado.getEstado());
    assertEquals(1, guardado.getIntentos());
    assertEquals("Email no ASCII", guardado.getErrorDetalle());
  }

  @Test
  @DisplayName("Purgar enviados antiguos invoca el repositorio con fecha límite")
  void purgarEnviadosAntiguos_EjecutaPurgaEnRepositorio() {
    OutboxNotificacionRepository repo = mock(OutboxNotificacionRepository.class);
    when(repo.purgarPorEstadoYFechaAnterior(eq(EstadoOutbox.ENVIADO), any(LocalDateTime.class)))
        .thenReturn(5);

    OutboxNotificacionDispatcher dispatcher =
        new OutboxNotificacionDispatcher(repo, List.of());
    dispatcher.purgarEnviadosAntiguos();

    verify(repo).purgarPorEstadoYFechaAnterior(eq(EstadoOutbox.ENVIADO), any(LocalDateTime.class));
  }
}
