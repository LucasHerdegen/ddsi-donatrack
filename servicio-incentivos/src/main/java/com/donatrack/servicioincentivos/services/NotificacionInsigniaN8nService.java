package com.donatrack.servicioincentivos.services;

import com.donatrack.servicioincentivos.clients.N8nWebhookClient;
import com.donatrack.servicioincentivos.dto.N8nInsigniaPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificacionInsigniaN8nService {
  private static final Logger log = LoggerFactory.getLogger(NotificacionInsigniaN8nService.class);
  private final N8nWebhookClient webhookClient;

  public NotificacionInsigniaN8nService(N8nWebhookClient webhookClient) {
    this.webhookClient = webhookClient;
  }

  public void publicarInsignia(String nombreDonante, String nombreInsignia, String descripcion) {
    try {
      webhookClient.publicarInsignia(new N8nInsigniaPayload(nombreDonante, nombreInsignia, descripcion));
    } catch (RuntimeException exception) {
      // La publicación externa no debe impedir que se otorgue/registre el incentivo.
      log.warn("No se pudo publicar la insignia ganada en n8n", exception);
    }
  }
}
