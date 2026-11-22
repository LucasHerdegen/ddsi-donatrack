package com.donatrack.apigateway.security;

import java.util.List;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

/**
 * Inyecta cabeceras HTTP de seguridad perimetral en todas las respuestas emitidas o enrutadas por
 * {@code api-gateway} sin sobrescribir directivas específicas de streaming (ej. gRPC-Web).
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class FiltroHeadersSeguridad implements WebFilter {

  private static final String HEADER_X_CONTENT_TYPE_OPTIONS = "X-Content-Type-Options";
  private static final String HEADER_X_FRAME_OPTIONS = "X-Frame-Options";
  private static final String HEADER_REFERRER_POLICY = "Referrer-Policy";
  private static final String HEADER_PERMISSIONS_POLICY = "Permissions-Policy";
  private static final String HEADER_HSTS = "Strict-Transport-Security";
  private static final String HEADER_X_FORWARDED_PROTO = "X-Forwarded-Proto";

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
    exchange.getResponse().beforeCommit(() -> {
      aplicarCabeceras(exchange.getRequest(), exchange.getResponse().getHeaders());
      return Mono.empty();
    });
    return chain.filter(exchange);
  }

  private void aplicarCabeceras(ServerHttpRequest request, HttpHeaders headers) {
    headers.putIfAbsent(HEADER_X_CONTENT_TYPE_OPTIONS, List.of("nosniff"));
    headers.putIfAbsent(HEADER_X_FRAME_OPTIONS, List.of("DENY"));
    headers.putIfAbsent(HEADER_REFERRER_POLICY, List.of("strict-origin-when-cross-origin"));
    headers.putIfAbsent(
        HEADER_PERMISSIONS_POLICY, List.of("geolocation=(), microphone=(), camera=()"));
    headers.putIfAbsent(HttpHeaders.CACHE_CONTROL, List.of("no-store"));

    if (esPeticionHttps(request)) {
      headers.putIfAbsent(HEADER_HSTS, List.of("max-age=31536000; includeSubDomains"));
    }
  }

  private boolean esPeticionHttps(ServerHttpRequest request) {
    String scheme = request.getURI().getScheme();
    if ("https".equalsIgnoreCase(scheme)) {
      return true;
    }
    String forwardedProto = request.getHeaders().getFirst(HEADER_X_FORWARDED_PROTO);
    return "https".equalsIgnoreCase(forwardedProto);
  }
}
