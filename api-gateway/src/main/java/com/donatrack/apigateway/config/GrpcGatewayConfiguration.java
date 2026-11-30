package com.donatrack.apigateway.config;

import com.donatrack.apigateway.security.PropiedadesCorsGateway;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;

/**
 * Configuración única y centralizada de CORS reactivo en {@code api-gateway} para llamadas REST
 * y gRPC-Web desde orígenes autorizados, manteniendo intacto el {@code HttpClient} HTTP/1.1
 * por defecto de Spring Cloud Gateway.
 */
@Configuration
public class GrpcGatewayConfiguration {

  private static final List<String> METODOS_PERMITIDOS =
      List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH");

  private static final List<String> CABECERAS_EXPUESTAS = List.of(
      "grpc-status",
      "grpc-message",
      "grpc-status-details-bin",
      "x-grpc-web",
      "Content-Type",
      "Content-Length",
      "X-Rate-Limit-Remaining",
      "Retry-After");

  @Bean
  @Order(Ordered.HIGHEST_PRECEDENCE)
  public CorsWebFilter grpcCorsWebFilter(PropiedadesCorsGateway propiedadesCors) {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOriginPatterns(propiedadesCors.getAllowedOrigins());
    config.setAllowedMethods(METODOS_PERMITIDOS);
    config.addAllowedHeader(CorsConfiguration.ALL);
    config.setExposedHeaders(CABECERAS_EXPUESTAS);
    config.setMaxAge(propiedadesCors.getMaxAgeSeconds());
    return new CorsWebFilter(exchange -> config);
  }
}
