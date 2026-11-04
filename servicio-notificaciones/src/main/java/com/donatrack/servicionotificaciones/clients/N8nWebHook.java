package com.donatrack.servicionotificaciones.clients;

import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionInsignia;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class N8nWebHook {
  private static final Duration TIMEOUT_CONEXION = Duration.ofSeconds(2);
  private static final Duration TIMEOUT_LECTURA = Duration.ofSeconds(5);

  private final RestClient restClient;
  private final String rutaInsignia;

  public N8nWebHook(RestClient.Builder builder,
      @Value("${n8n.url:http://localhost:5678}") String n8nUrl,
      @Value("${n8n.webhooks.insignia:/webhook/insignia-obtenida}") String rutaInsignia) {
    SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
    requestFactory.setConnectTimeout(TIMEOUT_CONEXION);
    requestFactory.setReadTimeout(TIMEOUT_LECTURA);
    this.restClient = builder.baseUrl(n8nUrl).requestFactory(requestFactory).build();
    this.rutaInsignia = rutaInsignia;
  }

  public void enviarInsignia(NotificacionInsignia dto) {
    restClient.post()
        .uri(rutaInsignia)
        .contentType(MediaType.APPLICATION_JSON)
        .body(dto)
        .retrieve()
        .toBodilessEntity();
  }
}
