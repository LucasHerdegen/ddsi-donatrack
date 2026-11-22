package com.donatrack.serviciologistica.listeners;

import com.donatrack.serviciologistica.config.DonacionesRabbitMQConfig;
import com.donatrack.serviciologistica.dtos.donaciones.DonacionAsignadaRequest;
import com.donatrack.serviciologistica.services.EntregasService;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@SuppressFBWarnings("EI_EXPOSE_REP2")
public class DonacionAsignadaListener {

  private final EntregasService entregasService;

  @RabbitListener(queues = DonacionesRabbitMQConfig.ASIGNACION_QUEUE)
  public void recibirDonacionAsignada(DonacionAsignadaRequest evento) {
    if (evento == null || evento.donacionId() == null) {
      log.warn("Evento de donación asignada nulo o sin donacionId recibido en logística");
      return;
    }
    try {
      entregasService.crearEntregaConDonacion(evento);
      log.info("Entrega registrada en logística para donación {}", evento.donacionId());
    } catch (Exception ex) {
      log.error(
          "Error procesando donacion.asignada para donación {}: {}",
          evento.donacionId(),
          ex.getMessage(),
          ex);
    }
  }
}
