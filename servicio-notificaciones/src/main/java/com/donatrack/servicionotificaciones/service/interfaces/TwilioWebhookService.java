package com.donatrack.servicionotificaciones.service.interfaces;

import com.donatrack.servicionotificaciones.dto.webhooks.TwilioEstadoMensajeRequest;
import org.springframework.scheduling.annotation.Async;

public interface TwilioWebhookService {
  void cambiarEstado(Long idNotifiacion, TwilioEstadoMensajeRequest estadoEmailRequest);
}
