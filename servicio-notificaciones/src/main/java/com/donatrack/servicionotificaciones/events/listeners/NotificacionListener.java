package com.donatrack.servicionotificaciones.events.listeners;

import com.donatrack.servicionotificaciones.domain.TipoContacto;
import com.donatrack.servicionotificaciones.dto.medios.DonanteContactoActualizadoRequest;
import com.donatrack.servicionotificaciones.dto.medios.MedioContactoRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificationRequest;
import com.donatrack.servicionotificaciones.events.UsuarioRegistradoEvent;
import com.donatrack.servicionotificaciones.exceptions.UsuarioNullException;
import com.donatrack.servicionotificaciones.service.impl.UsuariosServiceImpl;
import com.donatrack.servicionotificaciones.service.interfaces.MediosContactoService;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Inyeccion de dependencias de Spring")
public class NotificacionListener {

  private static final Logger log = LoggerFactory.getLogger(NotificacionListener.class);

  private final UsuariosServiceImpl usuariosService;
  private final MediosContactoService mediosContactoService;

  public NotificacionListener(
      UsuariosServiceImpl usuariosServiceImpl,
      MediosContactoService mediosContactoService) {
    this.usuariosService = usuariosServiceImpl;
    this.mediosContactoService = mediosContactoService;
  }

  @RabbitListener(
      queues = "${donatrack.events.queues.nueva-notificacion}",
      concurrency = "${donatrack.rabbitmq.nueva-notificacion.concurrency:4-8}")
  public void onNuevaNotificacion(NotificationRequest notificacionAsignacionRequest) {
    try {
      if (notificacionAsignacionRequest != null
          && notificacionAsignacionRequest.idUsuario() != null) {
        if (notificacionAsignacionRequest.email() != null
            && !notificacionAsignacionRequest.email().isBlank()) {
          mediosContactoService.crear(new MedioContactoRequest(
              notificacionAsignacionRequest.idUsuario(),
              notificacionAsignacionRequest.email(),
              TipoContacto.EMAIL,
              true));
        }
        if (notificacionAsignacionRequest.telefono() != null
            && !notificacionAsignacionRequest.telefono().isBlank()) {
          mediosContactoService.crear(new MedioContactoRequest(
              notificacionAsignacionRequest.idUsuario(),
              notificacionAsignacionRequest.telefono(),
              TipoContacto.WHATSAPP,
              false));
        }
      }
      usuariosService.notificar(notificacionAsignacionRequest);
    } catch (UsuarioNullException e) {
      log.error(
          "Error al procesar notificación: {}. El mensaje no será reintentado.",
          e.getMessage());
    }
  }

  @RabbitListener(
      queues = "${donatrack.events.queues.donante-contacto-actualizado}",
      concurrency = "${donatrack.rabbitmq.donante-contacto.concurrency:4-8}")
  public void onDonanteContactoActualizado(DonanteContactoActualizadoRequest request) {
    if (request == null || request.idUsuario() == null) {
      return;
    }
    try {
      mediosContactoService.sincronizarContactos(
          request.idUsuario(), request.email(), request.telefono());
    } catch (Exception e) {
      log.warn(
          "Error al sincronizar medios de contacto para usuario {}: {}",
          request.idUsuario(),
          e.getMessage());
    }
  }

  @RabbitListener(
      queues = "${donatrack.events.queues.usuario-registrado}",
      concurrency = "${donatrack.rabbitmq.usuario-registrado.concurrency:4-8}")
  public void onUsuarioRegistrado(UsuarioRegistradoEvent request) {
    if (request == null || request.id() == null) {
      return;
    }
    log.debug("Evento usuario registrado recibido en notificaciones: id={}", request.id());
    try {
      mediosContactoService.sincronizarContactos(
          request.id(), request.email(), null);
    } catch (Exception e) {
      log.warn(
          "Error al registrar medios de contacto para usuario registrado {}: {}",
          request.id(),
          e.getMessage());
    }
  }
}
