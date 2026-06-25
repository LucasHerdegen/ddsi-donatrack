package com.donatrack.serviciologistica.listeners;

import com.donatrack.serviciologistica.clients.NotificacionesClient;
import com.donatrack.serviciologistica.events.EntregaConfirmadaEvent;
import com.donatrack.serviciologistica.events.EntregaFallidaEvent;
import com.donatrack.serviciologistica.events.EntregaIniciadaEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class NotificacionesListener
{
  private final NotificacionesClient notificacionesClient;

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void notificarTraslado(EntregaIniciadaEvent event)
  {
    this.notificacionesClient.notificarInicioTraslado(event.getEntregaId());
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void notificarFalla(EntregaFallidaEvent event)
  {
    this.notificacionesClient.notificarFallaEntrega(event.getEntregaId());
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void notificarConfirmacion(EntregaConfirmadaEvent event)
  {
    this.notificacionesClient.notificarConfirmacionEntrega(event.getEntregaId());
  }
}
