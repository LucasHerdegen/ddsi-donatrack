package com.donatrack.servicionotificaciones.service.interfaces;

import com.donatrack.servicionotificaciones.dto.webhooks.SendgridEstadoEmailRequest;
import org.springframework.scheduling.annotation.Async;

public interface SendgridWebhookService {
  void cambiarEstado(SendgridEstadoEmailRequest estadoEmailRequest);
}
