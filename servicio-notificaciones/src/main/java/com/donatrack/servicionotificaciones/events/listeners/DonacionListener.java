package com.donatrack.servicionotificaciones.events.listeners;

import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionEntregaEnTraslado;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionEntregaFallida;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionEntregaRealizada;
import com.donatrack.servicionotificaciones.service.interfaces.DonanteService;
import com.donatrack.servicionotificaciones.service.interfaces.EntidadBeneficiariaService;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@SuppressFBWarnings(
    value = "EI_EXPOSE_REP2",
    justification = "Los servicios inyectados son singletons gestionados por Spring")
public class DonacionListener {

  private final DonanteService donanteService;
  private final EntidadBeneficiariaService entidadBeneficiariaService;

  public DonacionListener(DonanteService donanteService) {
    this(donanteService, null);
  }

  @Autowired
  public DonacionListener(
      DonanteService donanteService,
      EntidadBeneficiariaService entidadBeneficiariaService) {
    this.donanteService = donanteService;
    this.entidadBeneficiariaService = entidadBeneficiariaService;
  }

  @RabbitListener(queues = "notificaciones.donacion.asignacion.queue")
  public void recibirDonacionAsignada(NotificacionAsignacionRequest evento) {
    if (evento == null) {
      log.warn("Evento de donación asignada recibido como nulo");
      return;
    }

    if (evento.getIdUsuario() != null) {
      try {
        donanteService.notificarAsignacion(evento);
      } catch (Exception ex) {
        log.error(
            "Error al notificar asignación al donante {}: {}",
            evento.getIdUsuario(),
            ex.getMessage(),
            ex);
      }
    } else {
      log.warn(
          "No se recibió idUsuario de donante para notificar asignación de donación {}",
          evento.getDonacionId());
    }

    if (entidadBeneficiariaService != null) {
      if (evento.getEntidadUsuarioId() != null) {
        try {
          entidadBeneficiariaService.crearAsignacion(evento);
        } catch (Exception ex) {
          log.error(
              "Error al notificar asignación a la entidad usuario {}: {}",
              evento.getEntidadUsuarioId(),
              ex.getMessage(),
              ex);
        }
      } else {
        log.warn(
            "No se recibió entidadUsuarioId para notificar a la entidad beneficiaria {}",
            evento.getEntidadBeneficiariaId());
      }
    }
  }

  @RabbitListener(queues = "notificaciones.donacion.traslado.queue")
  public void recibirDonacionEnTraslado(NotificacionEntregaEnTraslado evento) {
    try {
      donanteService.notificarEnTraslado(evento);
    } catch (Exception ex) {
      log.error("Error al notificar donación en traslado: {}", ex.getMessage(), ex);
    }
  }

  @RabbitListener(queues = "notificaciones.donacion.entregada.queue")
  public void recibirDonacionEntregada(NotificacionEntregaRealizada evento) {
    try {
      donanteService.notificarEntrega(evento);
    } catch (Exception ex) {
      log.error("Error al notificar donación entregada: {}", ex.getMessage(), ex);
    }
  }

  @RabbitListener(queues = "notificaciones.donacion.fallida.queue")
  public void recibirDonacionFallida(NotificacionEntregaFallida evento) {
    try {
      donanteService.notificarEntregaFallida(evento);
    } catch (Exception ex) {
      log.error("Error al notificar donación fallida: {}", ex.getMessage(), ex);
    }
  }
}
