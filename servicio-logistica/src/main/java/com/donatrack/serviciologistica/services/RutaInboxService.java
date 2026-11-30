package com.donatrack.serviciologistica.services;

import com.donatrack.serviciologistica.domain.inbox.RutaInbox;
import java.util.Optional;

public interface RutaInboxService {

  boolean registrarWebhook(String requestId, String eventType, String payload, String firmaHmac);

  Optional<RutaInbox> buscarPorRequestId(String requestId);
}
