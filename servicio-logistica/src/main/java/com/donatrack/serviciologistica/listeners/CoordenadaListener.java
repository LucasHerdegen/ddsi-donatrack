package com.donatrack.serviciologistica.listeners;

import com.donatrack.serviciologistica.config.RabbitMQConfig;
import com.donatrack.serviciologistica.domain.transportes.Coordenada;
import com.donatrack.serviciologistica.dtos.coordenadas.CoordenadaMensajeDto;
import com.donatrack.serviciologistica.grpc.CamionStreamDispatcher;
import com.donatrack.serviciologistica.grpc.CoordinateSanitizer;
import com.donatrack.serviciologistica.repositories.CoordenadaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@edu.umd.cs.findbugs.annotations.SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class CoordenadaListener {

  private final CoordenadaRepository coordenadaRepository;
  private final CamionStreamDispatcher streamDispatcher;

  public CoordenadaListener(CoordenadaRepository coordenadaRepository) {
    this(coordenadaRepository, null);
  }

  @Autowired
  public CoordenadaListener(CoordenadaRepository coordenadaRepository,
                           @Autowired(required = false) CamionStreamDispatcher streamDispatcher) {
    this.coordenadaRepository = coordenadaRepository;
    this.streamDispatcher = streamDispatcher;
  }

  @RabbitListener(queues = RabbitMQConfig.QUEUE_COORDENADAS)
  public void recibirCoordenada(CoordenadaMensajeDto mensaje) {
    if (mensaje == null || mensaje.getCamionId() == null) {
      log.warn("CoordenadaMensajeDto nulo o sin camionId recibido");
      return;
    }

    if (!CoordinateSanitizer.isValid(mensaje.getLatitud(), mensaje.getLongitud())) {
      log.warn("Coordenada descartada por valores inválidos o fuera de rango para camión {}: ({}, {})",
          mensaje.getCamionId(), mensaje.getLatitud(), mensaje.getLongitud());
      return;
    }

    Coordenada coordenada = new Coordenada(mensaje.getCamionId(), mensaje.getLatitud(), mensaje.getLongitud());
    this.coordenadaRepository.guardar(coordenada);

    if (this.streamDispatcher != null) {
      this.streamDispatcher.publicarCoordenada(
          mensaje.getCamionId(),
          mensaje.getLatitud(),
          mensaje.getLongitud(),
          coordenada.getTimestamp()
      );
    }
  }
}
