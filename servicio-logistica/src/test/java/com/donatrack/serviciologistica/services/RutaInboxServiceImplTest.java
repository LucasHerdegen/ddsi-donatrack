package com.donatrack.serviciologistica.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.serviciologistica.domain.inbox.EstadoInbox;
import com.donatrack.serviciologistica.domain.inbox.RutaInbox;
import com.donatrack.serviciologistica.repositories.RutaInboxRepository;
import com.donatrack.serviciologistica.services.implem.RutaInboxServiceImpl;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RutaInboxServiceImplTest {

  @Mock
  private RutaInboxRepository inboxRepository;

  private RutaInboxService rutaInboxService;

  @BeforeEach
  void setUp() {
    this.rutaInboxService = new RutaInboxServiceImpl(this.inboxRepository, 5);
  }

  @Test
  @DisplayName("Happy Path: Mensaje nuevo se persiste con estado PENDIENTE e intentos en 0")
  void registrarWebhook_NuevoMensaje_GuardaEnInbox() {
    String requestId = "req-100";
    String eventType = "routing.completed";
    String payload = "{\"test\":true}";
    String firmaHmac = "sha256=firma123";

    when(this.inboxRepository.existePorRequestId(requestId)).thenReturn(false);

    boolean resultado = this.rutaInboxService.registrarWebhook(
        requestId, eventType, payload, firmaHmac);

    assertThat(resultado).isTrue();

    ArgumentCaptor<RutaInbox> captor = ArgumentCaptor.forClass(RutaInbox.class);
    verify(this.inboxRepository).guardar(captor.capture());

    RutaInbox guardado = captor.getValue();
    assertThat(guardado.getRequestId()).isEqualTo(requestId);
    assertThat(guardado.getEventType()).isEqualTo(eventType);
    assertThat(guardado.getPayload()).isEqualTo(payload);
    assertThat(guardado.getFirmaHmac()).isEqualTo(firmaHmac);
    assertThat(guardado.getEstado()).isEqualTo(EstadoInbox.PENDIENTE);
    assertThat(guardado.getIntentos()).isZero();
    assertThat(guardado.getMaxIntentos()).isEqualTo(5);
    assertThat(guardado.getFechaRecepcion()).isNotNull();
    assertThat(guardado.getProximoIntento()).isNotNull();
  }

  @Test
  @DisplayName("Happy Path: Mensaje duplicado se ignora idempotentemente sin re-insertar")
  void registrarWebhook_MensajeDuplicado_RetornaTrueSinGuardar() {
    String requestId = "req-duplicado";

    when(this.inboxRepository.existePorRequestId(requestId)).thenReturn(true);

    boolean resultado = this.rutaInboxService.registrarWebhook(
        requestId, "routing.completed", "{}", "sha256=abc");

    assertThat(resultado).isTrue();
    verify(this.inboxRepository, never()).guardar(any());
  }

  @Test
  @DisplayName("Happy Path: Consulta por requestId delega en repositorio")
  void buscarPorRequestId_DelegaEnRepositorio() {
    String requestId = "req-consulta";
    RutaInbox inbox = new RutaInbox(requestId, "routing.completed", "{}", "sha256=abc", 5);

    when(this.inboxRepository.buscarPorRequestId(requestId)).thenReturn(Optional.of(inbox));

    Optional<RutaInbox> encontrado = this.rutaInboxService.buscarPorRequestId(requestId);

    assertThat(encontrado).isPresent();
    assertThat(encontrado.get().getRequestId()).isEqualTo(requestId);
    verify(this.inboxRepository).buscarPorRequestId(requestId);
  }
}
