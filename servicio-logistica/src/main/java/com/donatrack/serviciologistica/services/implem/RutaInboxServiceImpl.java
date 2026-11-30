package com.donatrack.serviciologistica.services.implem;

import com.donatrack.serviciologistica.domain.inbox.RutaInbox;
import com.donatrack.serviciologistica.repositories.RutaInboxRepository;
import com.donatrack.serviciologistica.services.RutaInboxService;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RutaInboxServiceImpl implements RutaInboxService {

  private final RutaInboxRepository inboxRepository;
  private final int maxIntentos;

  public RutaInboxServiceImpl(
      RutaInboxRepository inboxRepository,
      @Value("${inbox.rutas.max-intentos:5}") int maxIntentos) {
    this.inboxRepository = inboxRepository;
    this.maxIntentos = maxIntentos;
  }

  @Override
  public boolean registrarWebhook(
      String requestId, String eventType, String payload, String firmaHmac) {
    if (this.inboxRepository.existePorRequestId(requestId)) {
      log.warn(
          "Mensaje de webhook duplicado recibido para requestId {}. "
              + "Omitiendo insercion en inbox (idempotente)",
          requestId);
      return true;
    }

    RutaInbox nuevoInbox = new RutaInbox(
        requestId,
        eventType,
        payload,
        firmaHmac,
        this.maxIntentos
    );

    this.inboxRepository.guardar(nuevoInbox);
    log.info("Mensaje de webhook persistido exitosamente en inbox para requestId: {}", requestId);
    return true;
  }

  @Override
  public Optional<RutaInbox> buscarPorRequestId(String requestId) {
    return this.inboxRepository.buscarPorRequestId(requestId);
  }
}
