package com.donatrack.serviciologistica.listeners;

import com.donatrack.serviciologistica.clients.NotificacionesClient;
import com.donatrack.serviciologistica.events.EntregaConfirmadaEvent;
import com.donatrack.serviciologistica.events.EntregaFallidaEvent;
import com.donatrack.serviciologistica.events.EntregaIniciadaEvent;
import org.bson.types.ObjectId;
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
    ObjectId id = new ObjectId();
    EntregaIniciadaEvent event = new EntregaIniciadaEvent(id);
    notificacionesListener.notificarTraslado(event);
    verify(notificacionesClient).notificarInicioTraslado(id);
  }

  @Test
  void notificarFalla_ShouldCallClient()
  {
    ObjectId id = new ObjectId();
    EntregaFallidaEvent event = new EntregaFallidaEvent(id);
    notificacionesListener.notificarFalla(event);
    verify(notificacionesClient).notificarFallaEntrega(id);
  }

  @Test
  void notificarConfirmacion_ShouldCallClient()
  {
    ObjectId id = new ObjectId();
    EntregaConfirmadaEvent event = new EntregaConfirmadaEvent(id, null);
    notificacionesListener.notificarConfirmacion(event);
    verify(notificacionesClient).notificarConfirmacionEntrega(id);
  }
}
