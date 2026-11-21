package com.donatrack.serviciologistica.listeners;

import com.donatrack.serviciologistica.clients.NotificacionesClient;
import com.donatrack.serviciologistica.events.EntregaConfirmadaEvent;
import com.donatrack.serviciologistica.events.EntregaFallidaEvent;
import com.donatrack.serviciologistica.events.EntregaIniciadaEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificacionesListener
{
  private final NotificacionesClient notificacionesClient;

  @EventListener
  public void notificarTraslado(EntregaIniciadaEvent event)
  {
    this.notificacionesClient.notificarInicioTraslado(event.getEntregaId());
  }

  @EventListener
  public void notificarFalla(EntregaFallidaEvent event)
  {
    this.notificacionesClient.notificarFallaEntrega(event.getEntregaId(), event.getMotivo());
  }

  @EventListener
  public void notificarConfirmacion(EntregaConfirmadaEvent event)
  {
    this.notificacionesClient.notificarConfirmacionEntrega(event.getEntregaId());
  }
}
