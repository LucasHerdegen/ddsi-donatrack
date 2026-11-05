package com.donatrack.apigateway.config;

import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;

/**
 * Configuracion de filtro CORS reactivo para llamadas gRPC-Web desde el navegador hacia
 * servicio-logistica-grpc, manteniendo intacto el {@code HttpClient} HTTP/1.1 por defecto
 * de Spring Cloud Gateway para todas las rutas REST.
 */
@Configuration
public class GrpcGatewayConfiguration {

  @Bean
  @Order(Ordered.HIGHEST_PRECEDENCE)
  public CorsWebFilter grpcCorsWebFilter() {
    CorsConfiguration config = new CorsConfiguration();
    config.addAllowedOriginPattern(CorsConfiguration.ALL);
    config.addAllowedMethod(CorsConfiguration.ALL);
    config.addAllowedHeader(CorsConfiguration.ALL);
    config.setExposedHeaders(List.of(
        "grpc-status",
        "grpc-message",
        "grpc-status-details-bin",
        "x-grpc-web",
        "Content-Type",
        "Content-Length",
        "X-Rate-Limit-Remaining",
        "Retry-After"));
    config.setMaxAge(3600L);
    return new CorsWebFilter(exchange -> config);
  }
}
