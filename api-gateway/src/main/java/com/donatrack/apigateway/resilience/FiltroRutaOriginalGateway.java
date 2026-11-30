package com.donatrack.apigateway.resilience;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Preserva la ruta externa original en los atributos del intercambio antes de que el filtro de
 * Circuit Breaker o el enrutamiento interno reescriban el request hacia {@code /fallback/**}.
 */
@Component
public class FiltroRutaOriginalGateway implements GlobalFilter, Ordered {

  public static final String ATRIBUTO_RUTA_ORIGINAL = "donatrack.gateway.rutaOriginal";
  private static final String PREFIJO_FALLBACK = "/fallback/";

  @Override
  public int getOrder() {
    return Ordered.HIGHEST_PRECEDENCE;
  }

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    String path = exchange.getRequest().getURI().getPath();
    if (path != null && !path.isBlank() && !path.startsWith(PREFIJO_FALLBACK)) {
      exchange.getAttributes().putIfAbsent(ATRIBUTO_RUTA_ORIGINAL, path);
    }
    return chain.filter(exchange);
  }
}
