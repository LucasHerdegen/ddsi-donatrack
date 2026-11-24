package com.donatrack.serviciologistica.listeners;

import com.donatrack.serviciologistica.clients.NotificacionesClient;
import com.donatrack.serviciologistica.events.EntregaConfirmadaEvent;
import com.donatrack.serviciologistica.events.EntregaFallidaEvent;
import com.donatrack.serviciologistica.events.EntregaIniciadaEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificacionesListener {
  private final NotificacionesClient notificacionesClient;

  @EventListener
  public void notificarTraslado(EntregaIniciadaEvent event) {
    try {
      this.notificacionesClient.notificarInicioTraslado(event.getEntregaId());
    } catch (RuntimeException ex) {
      log.warn(
          "No se pudo enviar notificación de traslado para entrega {}: {}",
          event.getEntregaId(),
          ex.getMessage());
    }
  }

  @EventListener
  public void notificarFalla(EntregaFallidaEvent event) {
    try {
      this.notificacionesClient.notificarFallaEntrega(event.getEntregaId(), event.getMotivo());
    } catch (RuntimeException ex) {
      log.warn(
          "No se pudo enviar notificación de entrega fallida para entrega {}: {}",
          event.getEntregaId(),
          ex.getMessage());
    }
  }

  @EventListener
  public void notificarConfirmacion(EntregaConfirmadaEvent event) {
    try {
      this.notificacionesClient.notificarConfirmacionEntrega(event.getEntregaId());
    } catch (RuntimeException ex) {
      log.warn(
          "No se pudo enviar notificación de confirmación para entrega {}: {}",
          event.getEntregaId(),
          ex.getMessage());
    }
  }
}
