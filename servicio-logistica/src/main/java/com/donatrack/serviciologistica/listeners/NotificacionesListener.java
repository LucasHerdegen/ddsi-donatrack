package com.donatrack.serviciologistica.listeners;

import com.donatrack.serviciologistica.events.EntregaConfirmadaEvent;
import com.donatrack.serviciologistica.events.EntregaFallidaEvent;
import com.donatrack.serviciologistica.events.EntregaIniciadaEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotificacionesListener
{

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void notificarTraslado(EntregaIniciadaEvent event)
  {

  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void notificarFalla(EntregaFallidaEvent event)
  {

  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void notificarConfirmacion(EntregaConfirmadaEvent event)
  {

  }
}
