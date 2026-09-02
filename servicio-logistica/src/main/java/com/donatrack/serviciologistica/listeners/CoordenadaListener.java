package com.donatrack.serviciologistica.listeners;

import com.donatrack.serviciologistica.config.RabbitMQConfig;
import com.donatrack.serviciologistica.domain.transportes.Coordenada;
import com.donatrack.serviciologistica.dtos.coordenadas.CoordenadaMensajeDto;
import com.donatrack.serviciologistica.repositories.CoordenadaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CoordenadaListener
{
  private final CoordenadaRepository coordenadaRepository;

  @RabbitListener(queues = RabbitMQConfig.QUEUE_COORDENADAS)
  public void recibirCoordenada(CoordenadaMensajeDto mensaje)
  {
    Coordenada coordenada = new Coordenada(mensaje.getCamionId(), mensaje.getLatitud(), mensaje.getLongitud());
    this.coordenadaRepository.guardar(coordenada);
  }
}
