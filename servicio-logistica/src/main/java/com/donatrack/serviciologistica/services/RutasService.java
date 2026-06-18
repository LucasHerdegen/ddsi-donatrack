package com.donatrack.serviciologistica.services;

import com.donatrack.serviciologistica.dtos.webhook.RequestWebhookBase;
import org.springframework.scheduling.annotation.Async;

public interface RutasService {
  @Async
  void gestionarRutas(RequestWebhookBase base);
}
