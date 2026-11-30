package com.donatrack.servicioincentivos.clients;

import com.donatrack.servicioincentivos.dto.N8nInsigniaPayload;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Duration;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class N8nWebhookClient {
  private static final Duration TIMEOUT_CONEXION = Duration.ofSeconds(3);
  private static final Duration TIMEOUT_LECTURA = Duration.ofSeconds(25);
  private final RestClient restClient;
  private final String webhookPath;

  public N8nWebhookClient(
      RestClient.Builder builder,
      @Value("${n8n.url:http://localhost:5678}") String baseUrl,
      @Value("${n8n.webhook-path:/webhook/insignia-obtenida}") String webhookPath) {
    SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
    requestFactory.setConnectTimeout(TIMEOUT_CONEXION);
    requestFactory.setReadTimeout(TIMEOUT_LECTURA);
    this.restClient = builder.baseUrl(baseUrl).requestFactory(requestFactory).build();
    this.webhookPath = webhookPath;
  }

  public Optional<String> publicarInsignia(N8nInsigniaPayload payload) {
    N8nPublicacionResponse response = restClient.post()
        .uri(webhookPath)
        .contentType(MediaType.APPLICATION_JSON)
        .body(payload)
        .retrieve()
        .body(N8nPublicacionResponse.class);
    if (response == null || response.urlPublicacion() == null
        || response.urlPublicacion().isBlank()) {
      return Optional.empty();
    }
    return Optional.of(response.urlPublicacion().trim());
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  private record N8nPublicacionResponse(String urlPublicacion) {
  }
}
