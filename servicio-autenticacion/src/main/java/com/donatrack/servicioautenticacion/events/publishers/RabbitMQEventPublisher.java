package com.donatrack.servicioautenticacion.events.publishers;

import com.donatrack.servicioautenticacion.config.RabbitMQConfig;
import com.donatrack.servicioautenticacion.events.UsuarioRegistradoEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitMQEventPublisher
{

  private final RabbitTemplate rabbitTemplate;

  @Async
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onUsuarioRegistrado(UsuarioRegistradoEvent event)
  {
    log.info("Publicando evento de usuario registrado en RabbitMQ: {}", event);
    rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_AUTH_NAME, RabbitMQConfig.ROUTING_KEY_USUARIO_REGISTRADO, event);
  }
}
