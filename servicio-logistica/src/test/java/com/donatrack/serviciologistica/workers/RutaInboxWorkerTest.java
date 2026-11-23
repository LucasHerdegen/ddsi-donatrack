package com.donatrack.serviciologistica.workers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.serviciologistica.domain.inbox.EstadoInbox;
import com.donatrack.serviciologistica.domain.inbox.RutaInbox;
import com.donatrack.serviciologistica.dtos.webhook.RequestWebhookError;
import com.donatrack.serviciologistica.dtos.webhook.RequestWebhookSuccess;
import com.donatrack.serviciologistica.repositories.RutaInboxRepository;
import com.donatrack.serviciologistica.services.RutasService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.LocalDateTime;
import java.util.List;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RutaInboxWorkerTest {

  @Mock
  private RutaInboxRepository inboxRepository;

  @Mock
  private RutasService rutasService;

  private RutaInboxWorker worker;

  private final ObjectMapper objectMapper = new ObjectMapper()
      .registerModule(new JavaTimeModule());

  @BeforeEach
  void setUp() {
    this.worker = new RutaInboxWorker(
        this.inboxRepository,
        this.rutasService,
        this.objectMapper
    );
  }

  @Test
  @DisplayName("Happy Path: Mensaje routing.completed se procesa y actualiza a PROCESADO")
  void procesarInbox_CompletadoExitoso_ActualizaAProcesado() {
    String payload = """
        {
          "event_id": "evt-100",
          "event_type": "routing.completed",
          "request_id": "req-100",
          "timestamp": "2026-11-23T16:00:00Z",
          "data": {
            "routes": [],
            "unassignedDeliveries": []
          }
        }
        """;
    RutaInbox item = new RutaInbox("req-100", "routing.completed", payload, "sha256=123", 5);
    ObjectId id = new ObjectId();
    item.setId(id);

    when(this.inboxRepository.buscarPendientes(any(), anyInt())).thenReturn(List.of(item));
    when(this.inboxRepository.bloquearParaProcesar(id)).thenReturn(item);

    this.worker.procesarInbox();

    verify(this.rutasService).gestionarRutasExitosas(any(RequestWebhookSuccess.class));
    assertThat(item.getEstado()).isEqualTo(EstadoInbox.PROCESADO);
    assertThat(item.getFechaProcesamiento()).isNotNull();
    assertThat(item.getUltimoError()).isNull();
    verify(this.inboxRepository).actualizar(item);
  }

  @Test
  @DisplayName("Happy Path: Mensaje routing.failed invoca gestionarRutasErroneas y pasa a PROCESADO")
  void procesarInbox_RutaFallida_InvocaGestionarErroneas() {
    String payload = """
        {
          "event_id": "evt-200",
          "event_type": "routing.failed",
          "request_id": "req-200",
          "timestamp": "2026-11-23T16:00:00Z",
          "error": {
            "code": "UNPROCESSABLE_ROUTE",
            "message": "Capacidad excedida"
          }
        }
        """;
    RutaInbox item = new RutaInbox("req-200", "routing.failed", payload, "sha256=123", 5);
    ObjectId id = new ObjectId();
    item.setId(id);

    when(this.inboxRepository.buscarPendientes(any(), anyInt())).thenReturn(List.of(item));
    when(this.inboxRepository.bloquearParaProcesar(id)).thenReturn(item);

    this.worker.procesarInbox();

    verify(this.rutasService).gestionarRutasErroneas(any(RequestWebhookError.class));
    assertThat(item.getEstado()).isEqualTo(EstadoInbox.PROCESADO);
    verify(this.inboxRepository).actualizar(item);
  }

  @Test
  @DisplayName("Concurrencia: Mensaje bloqueado por otra instancia es omitido")
  void procesarInbox_BloqueoConcurrente_Omitido() {
    RutaInbox item = new RutaInbox("req-300", "routing.completed", "{}", "sha256=123", 5);
    ObjectId id = new ObjectId();
    item.setId(id);

    when(this.inboxRepository.buscarPendientes(any(), anyInt())).thenReturn(List.of(item));
    when(this.inboxRepository.bloquearParaProcesar(id)).thenReturn(null);

    this.worker.procesarInbox();

    verify(this.rutasService, never()).gestionarRutasExitosas(any());
    verify(this.rutasService, never()).gestionarRutasErroneas(any());
  }

  @Test
  @DisplayName("Failing Path: Error transitorio incrementa intento y programa backoff manteniendo PENDIENTE")
  void procesarInbox_FalloTransitorio_IncrementaIntentosYProgramaBackoff() {
    String payload = """
        {
          "event_id": "evt-400",
          "event_type": "routing.completed",
          "request_id": "req-400",
          "timestamp": "2026-11-23T16:00:00Z",
          "data": { "routes": [] }
        }
        """;
    RutaInbox item = new RutaInbox("req-400", "routing.completed", payload, "sha256=123", 5);
    ObjectId id = new ObjectId();
    item.setId(id);

    when(this.inboxRepository.buscarPendientes(any(), anyInt())).thenReturn(List.of(item));
    when(this.inboxRepository.bloquearParaProcesar(id)).thenReturn(item);
    doThrow(new RuntimeException("Fallo conexion MongoDB"))
        .when(this.rutasService).gestionarRutasExitosas(any());

    this.worker.procesarInbox();

    assertThat(item.getEstado()).isEqualTo(EstadoInbox.PENDIENTE);
    assertThat(item.getIntentos()).isEqualTo(1);
    assertThat(item.getUltimoError()).contains("Fallo conexion MongoDB");
    assertThat(item.getProximoIntento()).isAfter(LocalDateTime.now().minusSeconds(1));
    verify(this.inboxRepository).actualizar(item);
  }

  @Test
  @DisplayName("Failing Path: Superar limite de intentos marca el registro como FALLIDO")
  void procesarInbox_SuperaLimiteIntentos_MarcaComoFallido() {
    String payload = """
        {
          "event_id": "evt-500",
          "event_type": "routing.completed",
          "request_id": "req-500",
          "timestamp": "2026-11-23T16:00:00Z",
          "data": { "routes": [] }
        }
        """;
    RutaInbox item = new RutaInbox("req-500", "routing.completed", payload, "sha256=123", 5);
    ObjectId id = new ObjectId();
    item.setId(id);
    item.setIntentos(4);

    when(this.inboxRepository.buscarPendientes(any(), anyInt())).thenReturn(List.of(item));
    when(this.inboxRepository.bloquearParaProcesar(id)).thenReturn(item);
    doThrow(new RuntimeException("Fallo persistente"))
        .when(this.rutasService).gestionarRutasExitosas(any());

    this.worker.procesarInbox();

    assertThat(item.getEstado()).isEqualTo(EstadoInbox.FALLIDO);
    assertThat(item.getIntentos()).isEqualTo(5);
    assertThat(item.getUltimoError()).contains("Fallo persistente");
    verify(this.inboxRepository).actualizar(item);
  }

  @Test
  @DisplayName("Failing Path: JSON corrupto o invalido marca inmediatamente como FALLIDO sin reintentos")
  void procesarInbox_JsonCorrupto_MarcaComoFallidoInmediatamente() {
    String payload = "{ invalid json content }";
    RutaInbox item = new RutaInbox("req-corrupto", "routing.completed", payload, "sha256=123", 5);
    ObjectId id = new ObjectId();
    item.setId(id);

    when(this.inboxRepository.buscarPendientes(any(), anyInt())).thenReturn(List.of(item));
    when(this.inboxRepository.bloquearParaProcesar(id)).thenReturn(item);

    this.worker.procesarInbox();

    assertThat(item.getEstado()).isEqualTo(EstadoInbox.FALLIDO);
    assertThat(item.getUltimoError()).contains("JSON invalido o corrupto");
    verify(this.rutasService, never()).gestionarRutasExitosas(any());
    verify(this.inboxRepository).actualizar(item);
  }

  @Test
  @DisplayName("Happy Path: Purgado de mensajes antiguos invoca repositorio")
  void purgarMensajesAntiguos_InvocaRepositorio() {
    this.worker.purgarMensajesAntiguos();

    ArgumentCaptor<LocalDateTime> captor = ArgumentCaptor.forClass(LocalDateTime.class);
    verify(this.inboxRepository).purgarProcesadosAnterioresA(captor.capture());
    assertThat(captor.getValue()).isBefore(LocalDateTime.now().minusDays(6));
  }
}
