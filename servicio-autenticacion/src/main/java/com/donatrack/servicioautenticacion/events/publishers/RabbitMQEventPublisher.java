package com.donatrack.servicioautenticacion.events.publishers;

import com.donatrack.servicioautenticacion.config.RabbitMQConfig;
import com.donatrack.servicioautenticacion.events.UsuarioRegistradoEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitMQEventPublisher {

  private final RabbitTemplate rabbitTemplate;

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
  public void onUsuarioRegistrado(UsuarioRegistradoEvent event) {
    log.debug("Publicando evento de usuario registrado en RabbitMQ: id={}", event.id());
    try {
      rabbitTemplate.convertAndSend(
          RabbitMQConfig.EXCHANGE_AUTH_NAME,
          RabbitMQConfig.ROUTING_KEY_USUARIO_REGISTRADO,
          event);
    } catch (Exception ex) {
      log.warn(
          "No se pudo publicar usuario.registrado para id={}: {}",
          event.id(),
          ex.getMessage());
    }
  }
}
