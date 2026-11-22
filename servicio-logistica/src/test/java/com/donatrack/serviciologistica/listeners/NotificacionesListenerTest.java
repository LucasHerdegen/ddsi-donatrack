package com.donatrack.serviciologistica.listeners;

import static org.mockito.Mockito.verify;

import com.donatrack.serviciologistica.clients.NotificacionesClient;
import com.donatrack.serviciologistica.events.EntregaConfirmadaEvent;
import com.donatrack.serviciologistica.events.EntregaFallidaEvent;
import com.donatrack.serviciologistica.events.EntregaIniciadaEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificacionesListenerTest {

  @Mock
  private NotificacionesClient notificacionesClient;

  @InjectMocks
  private NotificacionesListener notificacionesListener;

  @Test
  void notificarTraslado_ShouldCallClient() {
    Long id = 1L;
    EntregaIniciadaEvent event = new EntregaIniciadaEvent(id);
    notificacionesListener.notificarTraslado(event);
    verify(notificacionesClient).notificarInicioTraslado(id);
  }

  @Test
  void notificarFalla_ShouldCallClient() {
    Long id = 1L;
    String motivo = "Institucion cerrada";
    EntregaFallidaEvent event = new EntregaFallidaEvent(id, motivo);
    notificacionesListener.notificarFalla(event);
    verify(notificacionesClient).notificarFallaEntrega(id, motivo);
  }

  @Test
  void notificarConfirmacion_ShouldCallClient() {
    Long id = 1L;
    EntregaConfirmadaEvent event = new EntregaConfirmadaEvent(id, null);
    notificacionesListener.notificarConfirmacion(event);
    verify(notificacionesClient).notificarConfirmacionEntrega(id);
  }
}
