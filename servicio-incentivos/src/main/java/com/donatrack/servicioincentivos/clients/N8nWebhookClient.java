package com.donatrack.servicioincentivos.clients;

import com.donatrack.servicioincentivos.dto.N8nInsigniaPayload;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class N8nWebhookClient {
  private final RestClient restClient;
  private final String webhookPath;

  public N8nWebhookClient(
      RestClient.Builder builder,
      @Value("${n8n.url:http://localhost:5678}") String baseUrl,
      @Value("${n8n.webhook-path:/webhook-test/ee97e231-5504-4dad-bcda-c1d005921b8f}") String webhookPath) {
    this.restClient = builder.baseUrl(baseUrl).build();
    this.webhookPath = webhookPath;
  }

  public void publicarInsignia(N8nInsigniaPayload payload) {
    restClient.post()
        .uri(webhookPath)
        .contentType(MediaType.APPLICATION_JSON)
        .body(payload)
        .retrieve()
        .toBodilessEntity();
  }
}
