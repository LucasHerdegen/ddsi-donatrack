package com.donatrack.serviciologistica.listeners;

import com.donatrack.serviciologistica.events.EntregaConfirmadaEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class DonacionesListener
{
  private final AmqpTemplate rabbitTemplate;

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void notificarConfirmacionADonaciones(EntregaConfirmadaEvent event)
  {
    Map<String, Object> payload = new HashMap<>();
    payload.put("donacionId", event.getEntregaId());
    payload.put("fotos", event.getFotos());

    this.rabbitTemplate.convertAndSend("donaciones.topic", "donacion.entregada", payload);
  }
}
