package com.donatrack.serviciologistica.services.implem;

import com.donatrack.serviciologistica.config.RabbitMQConfig;
import com.donatrack.serviciologistica.dtos.coordenadas.CoordenadaMensajeDto;
import com.donatrack.serviciologistica.exceptions.CamionNullException;
import com.donatrack.serviciologistica.repositories.CamionRepository;
import com.donatrack.serviciologistica.services.CoordenadaService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CoordenadaServiceImpl implements CoordenadaService {
  private final AmqpTemplate rabbitTemplate;
  private final CamionRepository camionRepository;

  @Override
  public void publicar(CoordenadaMensajeDto mensaje) {
    if (mensaje == null || mensaje.getCamionId() == null) {
      throw new IllegalArgumentException("El camión y sus coordenadas son obligatorios");
    }
    if (this.camionRepository.getCamionPorId(mensaje.getCamionId()) == null) {
      throw new CamionNullException("No existe camión con id: " + mensaje.getCamionId());
    }
    rabbitTemplate.convertAndSend(
        RabbitMQConfig.EXCHANGE_COORDENADAS,
        RabbitMQConfig.ROUTING_KEY_COORDENADAS,
        mensaje
    );
  }
}
