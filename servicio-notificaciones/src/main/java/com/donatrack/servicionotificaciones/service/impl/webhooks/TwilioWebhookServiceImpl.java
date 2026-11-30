package com.donatrack.servicionotificaciones.service.impl.webhooks;

import com.donatrack.servicionotificaciones.domain.Notificacion;
import com.donatrack.servicionotificaciones.dto.webhooks.TwilioEstadoMensajeRequest;
import com.donatrack.servicionotificaciones.repositories.NotificacionRepository;
import com.donatrack.servicionotificaciones.service.interfaces.TwilioWebhookService;
import java.util.Optional;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
class TwilioWebhookServiceImpl implements TwilioWebhookService {
  private final NotificacionRepository notificacionRepository;

  public TwilioWebhookServiceImpl(NotificacionRepository notificacionRepository) {
    this.notificacionRepository = notificacionRepository;
  }

  @Async
  @Override
  public void cambiarEstado(Long idNotificacion, TwilioEstadoMensajeRequest estadoEmailRequest) {
    if (estadoEmailRequest.estado().equals("sent")) {
      Optional<Notificacion> optionalNotificacion = this.notificacionRepository.findById(idNotificacion);

      if (optionalNotificacion.isEmpty()) {
        throw new RuntimeException("No se encontro la notificacion con id" + idNotificacion);
      }

      Notificacion notificacion = optionalNotificacion.get();
      notificacion.completar();
      this.notificacionRepository.save(notificacion);
    }
  }

}
