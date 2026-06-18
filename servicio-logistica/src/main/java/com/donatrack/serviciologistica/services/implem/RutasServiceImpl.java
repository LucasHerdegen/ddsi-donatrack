package com.donatrack.serviciologistica.services.implem;


import com.donatrack.serviciologistica.dtos.webhook.RequestWebhookBase;
import com.donatrack.serviciologistica.services.RutasService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class RutasServiceImpl implements RutasService {
  @Override
  @Async
  public void gestionarRutas(RequestWebhookBase base) {
    //TODO: Acá ocurriría todo le caso de uso
  }
}
