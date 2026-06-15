package com.donatrack.serviciologistica.services.implem;

import com.donatrack.serviciologistica.config.RabbitMQConfig;
import com.donatrack.serviciologistica.dtos.coordenadas.CoordenadaMensajeDto;
import com.donatrack.serviciologistica.services.CoordenadaService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CoordenadaServiceImpl implements CoordenadaService
{
  private final AmqpTemplate rabbitTemplate;

  @Override
  public void publicar(CoordenadaMensajeDto mensaje)
  {
    rabbitTemplate.convertAndSend(
        RabbitMQConfig.EXCHANGE_COORDENADAS,
        RabbitMQConfig.ROUTING_KEY_COORDENADAS,
        mensaje
    );
  }
}
