package com.donatrack.servicioincentivos.listeners;

import com.donatrack.servicioincentivos.dto.DonacionEntregadaRequest;
import com.donatrack.servicioincentivos.dto.DonacionEventoRequest;
import com.donatrack.servicioincentivos.services.implem.DonacionServiceImplem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class IncentivosListener {

  private static final Logger log = LoggerFactory.getLogger(IncentivosListener.class);

  private final DonacionServiceImplem donacionServiceImplem;

  public IncentivosListener(DonacionServiceImplem donacionServiceImplem) {
    this.donacionServiceImplem = donacionServiceImplem;
  }
  @RabbitListener(queues = "${donatrack.events.queues.nueva-donacion}")
  public void onNuevaDonacion(DonacionEventoRequest request) {
    log.info("Recibido evento de nueva donación: {}", request);
    try {
      donacionServiceImplem.procesarEventoDonacion(request);
    } catch (Exception e) {
      log.error("Error al procesar nueva donación: {}", e.getMessage());
    }
  }

  @RabbitListener(queues = "${donatrack.events.queues.nueva-entrega}")
  public void onDonacionEntregada(DonacionEntregadaRequest request) {
    log.info("Recibido evento de donación entregada: {}", request);
    try {
      donacionServiceImplem.procesarDonacionEntregada(request.donacionId(), request);
    } catch (Exception e) {
      log.error("Error al procesar donación entregada: {}", e.getMessage());
    }
  }

}
