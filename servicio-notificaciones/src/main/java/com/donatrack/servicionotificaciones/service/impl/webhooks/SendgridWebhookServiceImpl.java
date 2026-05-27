package com.donatrack.servicionotificaciones.service.impl.webhooks;

import com.donatrack.servicionotificaciones.domain.Notificacion;
import com.donatrack.servicionotificaciones.dto.webhooks.SendgridEstadoEmailRequest;
import com.donatrack.servicionotificaciones.repositories.NotificacionRepository;
import com.donatrack.servicionotificaciones.service.interfaces.SendgridWebhookService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
class SendgridWebhookServiceImpl implements SendgridWebhookService {
  private final NotificacionRepository notificacionRepository;

  public SendgridWebhookServiceImpl(NotificacionRepository notificacionRepository) {
    this.notificacionRepository = notificacionRepository;
  }

  @Async
  @Override
  public void cambiarEstado(SendgridEstadoEmailRequest estadoEmailRequest) {
    if (estadoEmailRequest.event().equals("delivered")) {
      var optionalNotificacion = this.notificacionRepository.findById(estadoEmailRequest.idNotificacion());
      if (optionalNotificacion.isEmpty()) {
        throw new RuntimeException("No se encontro a la notificacion con ID " + estadoEmailRequest.idNotificacion());
      }

      Notificacion notificacion = optionalNotificacion.get();

      notificacion.completar();

      this.notificacionRepository.save(notificacion);
    }
  }
}
