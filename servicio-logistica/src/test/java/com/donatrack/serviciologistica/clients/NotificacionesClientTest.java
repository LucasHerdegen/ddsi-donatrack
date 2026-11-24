package com.donatrack.serviciologistica.clients;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.serviciologistica.domain.entregas.Bien;
import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.dtos.clients.NotificationRequest;
import com.donatrack.serviciologistica.dtos.clients.TipoUser;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class NotificacionesClientTest {

  @Mock
  private AmqpTemplate rabbitTemplate;

  @Mock
  private EntregasRepository entregasRepository;

  private NotificacionesClient client;

  @BeforeEach
  void setUp() {
    client = new NotificacionesClient(rabbitTemplate, entregasRepository);
    ReflectionTestUtils.setField(client, "exchange", "eventos");
    ReflectionTestUtils.setField(client, "routingKey", "nueva.notificacion");
  }

  @Test
  @DisplayName("notificarConfirmacionEntrega incluye agradecimiento y referencia al comprobante")
  void notificarConfirmacionEntrega_IncluyeDetalleEnMensajes() {
    Entrega entrega = new Entrega(
        11L,
        3L,
        List.of(new Bien("Lote de camperas", "", "unidades", 25)),
        "Calle Asborno 840, Belén de Escobar",
        -34.35115,
        -58.7898,
        10.0,
        0.5,
        21L);
    entrega.setEntidadUsuarioId(23L);
    entrega.setFechaEntregada(LocalDate.of(2026, 11, 23));
    when(entregasRepository.getEntrega(11L)).thenReturn(entrega);

    client.notificarConfirmacionEntrega(11L);

    ArgumentCaptor<NotificationRequest> captor = ArgumentCaptor.forClass(NotificationRequest.class);
    verify(rabbitTemplate, times(2))
        .convertAndSend(eq("eventos"), eq("nueva.notificacion"), captor.capture());

    List<NotificationRequest> enviadas = captor.getAllValues();
    assertThat(enviadas.get(0).idUsuario()).isEqualTo(3L);
    assertThat(enviadas.get(0).tipo()).isEqualTo(TipoUser.DONANTE);
    assertThat(enviadas.get(0).mensaje())
        .contains("#11")
        .contains("Calle Asborno 840, Belén de Escobar")
        .containsIgnoringCase("gracias")
        .containsIgnoringCase("comprobante")
        .contains("25 unidades de Lote de camperas")
        .contains("23/11/2026");

    assertThat(enviadas.get(1).idUsuario()).isEqualTo(23L);
    assertThat(enviadas.get(1).tipo()).isEqualTo(TipoUser.ENTIDAD_BENEFICIARIA);
    assertThat(enviadas.get(1).mensaje()).contains("#11");
  }

  @Test
  @DisplayName("notificarConfirmacionEntrega omite envío cuando usuario destinatario es nulo")
  void notificarConfirmacionEntrega_SinDonante_NoPublicaParaNull() {
    Entrega entrega = new Entrega(
        16L,
        null,
        List.of(),
        "Calle Asborno 840",
        -34.35115,
        -58.7898,
        10.0,
        0.5,
        17L);
    when(entregasRepository.getEntrega(16L)).thenReturn(entrega);

    client.notificarConfirmacionEntrega(16L);

    ArgumentCaptor<NotificationRequest> captor = ArgumentCaptor.forClass(NotificationRequest.class);
    verify(rabbitTemplate, times(1))
        .convertAndSend(anyString(), anyString(), captor.capture());
    assertThat(captor.getValue().idUsuario()).isEqualTo(17L);
    assertThat(captor.getValue().tipo()).isEqualTo(TipoUser.ENTIDAD_BENEFICIARIA);
  }
}
