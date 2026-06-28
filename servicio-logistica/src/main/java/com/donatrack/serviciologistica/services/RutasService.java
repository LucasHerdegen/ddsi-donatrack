package com.donatrack.serviciologistica.services;

import com.donatrack.serviciologistica.dtos.webhook.RequestWebhookBase;
import com.donatrack.serviciologistica.dtos.webhook.RequestWebhookError;
import com.donatrack.serviciologistica.dtos.webhook.RequestWebhookSuccess;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import org.springframework.scheduling.annotation.Async;

public interface RutasService {
  @Async
  void gestionarRutasErroneas(RequestWebhookError request);

  @Async
  void gestionarRutasExitosas(RequestWebhookSuccess request);
}
