package com.donatrack.serviciologistica.clients;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.dtos.clients.NotificationRequest;
import com.donatrack.serviciologistica.dtos.clients.TipoUser;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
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
  @DisplayName("notificarConfirmacionEntrega incluye ID de donacion, destino y entidadUsuarioId")
  void notificarConfirmacionEntrega_IncluyeDetalleEnMensajes() {
    Entrega entrega = new Entrega(
        11L,
        3L,
        List.of(),
        "Calle Asborno 840, Belén de Escobar",
        -34.35115,
        -58.7898,
        10.0,
        0.5,
        21L);
    entrega.setEntidadUsuarioId(23L);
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
        .contains("Calle Asborno 840, Belén de Escobar");

    assertThat(enviadas.get(1).idUsuario()).isEqualTo(23L);
    assertThat(enviadas.get(1).tipo()).isEqualTo(TipoUser.ENTIDAD_BENEFICIARIA);
    assertThat(enviadas.get(1).mensaje()).contains("#11");
  }
}
