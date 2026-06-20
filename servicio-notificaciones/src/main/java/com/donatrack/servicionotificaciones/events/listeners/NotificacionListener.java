package com.donatrack.servicionotificaciones.events.listeners;


import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificationRequest;
import com.donatrack.servicionotificaciones.service.impl.UsuariosServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificacionListener {

  private static final Logger log = LoggerFactory.getLogger(NotificacionListener.class);

  private final UsuariosServiceImpl usuariosService;

  public NotificacionListener(UsuariosServiceImpl usuariosServiceImpl) {
    this.usuariosService = usuariosServiceImpl;
  }

  @RabbitListener(queues = "${donatrack.events.queues.nueva-notificacion}")
  public void onNuevaNotificacion(NotificationRequest notificacionAsignacionRequest) {
    usuariosService.notificar(notificacionAsignacionRequest);
  }


}
