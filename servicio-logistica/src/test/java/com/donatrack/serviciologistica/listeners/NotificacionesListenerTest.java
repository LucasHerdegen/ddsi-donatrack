package com.donatrack.serviciologistica.listeners;

import com.donatrack.serviciologistica.clients.NotificacionesClient;
import com.donatrack.serviciologistica.events.EntregaConfirmadaEvent;
import com.donatrack.serviciologistica.events.EntregaFallidaEvent;
import com.donatrack.serviciologistica.events.EntregaIniciadaEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NotificacionesListenerTest
{

  @Mock
  private NotificacionesClient notificacionesClient;

  @InjectMocks
  private NotificacionesListener notificacionesListener;

  @Test
  void notificarTraslado_ShouldCallClient()
  {
    EntregaIniciadaEvent event = new EntregaIniciadaEvent(1L);
    notificacionesListener.notificarTraslado(event);
    verify(notificacionesClient).notificarInicioTraslado(1L);
  }

  @Test
  void notificarFalla_ShouldCallClient()
  {
    EntregaFallidaEvent event = new EntregaFallidaEvent(2L);
    notificacionesListener.notificarFalla(event);
    verify(notificacionesClient).notificarFallaEntrega(2L);
  }

  @Test
  void notificarConfirmacion_ShouldCallClient()
  {
    EntregaConfirmadaEvent event = new EntregaConfirmadaEvent(3L, null);
    notificacionesListener.notificarConfirmacion(event);
    verify(notificacionesClient).notificarConfirmacionEntrega(3L);
  }
}
