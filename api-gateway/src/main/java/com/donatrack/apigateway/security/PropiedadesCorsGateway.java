package com.donatrack.apigateway.security;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Propiedades centralizadas de CORS para {@code api-gateway} (REST y gRPC-Web).
 */
@Component
@ConfigurationProperties(prefix = "gateway.cors")
public class PropiedadesCorsGateway {

  private List<String> allowedOrigins =
      new ArrayList<>(List.of("http://localhost:8085", "http://127.0.0.1:8085"));
  private long maxAgeSeconds = 3600L;

  public List<String> getAllowedOrigins() {
    return List.copyOf(this.allowedOrigins);
  }

  public void setAllowedOrigins(List<String> allowedOrigins) {
    if (allowedOrigins == null) {
      this.allowedOrigins = new ArrayList<>();
      return;
    }
    List<String> limpios = new ArrayList<>();
    for (String origin : allowedOrigins) {
      if (origin != null && !origin.isBlank()) {
        limpios.add(origin.trim());
      }
    }
    this.allowedOrigins = limpios;
  }

  public long getMaxAgeSeconds() {
    return this.maxAgeSeconds;
  }

  public void setMaxAgeSeconds(long maxAgeSeconds) {
    this.maxAgeSeconds = maxAgeSeconds;
  }
}
