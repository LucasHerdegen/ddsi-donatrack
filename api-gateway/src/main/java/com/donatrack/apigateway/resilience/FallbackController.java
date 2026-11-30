package com.donatrack.apigateway.resilience;

import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.GATEWAY_ORIGINAL_REQUEST_URL_ATTR;

import com.donatrack.apigateway.error.RespuestaErrorGateway;
import java.net.URI;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Endpoint interno de degradación controlada invocado por los Circuit Breakers de
 * {@code api-gateway} cuando un microservicio destino está caído o no responde a tiempo.
 */
@RestController
@RequestMapping("/fallback")
public class FallbackController {

  @RequestMapping("/{servicio}")
  public Mono<ResponseEntity<RespuestaErrorGateway>> fallbackServicio(
      @PathVariable String servicio, ServerWebExchange exchange) {
    String rutaOriginal = resolverRutaOriginal(exchange);
    String mensaje = "El servicio " + servicio
        + " no está disponible temporalmente. Intentá nuevamente en unos instantes.";
    RespuestaErrorGateway cuerpo =
        RespuestaErrorGateway.servicioNoDisponible(servicio, mensaje, rutaOriginal);

    return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
        .contentType(MediaType.APPLICATION_JSON)
        .body(cuerpo));
  }

  private String resolverRutaOriginal(ServerWebExchange exchange) {
    Object rutaGuardada = exchange.getAttribute(FiltroRutaOriginalGateway.ATRIBUTO_RUTA_ORIGINAL);
    if (rutaGuardada instanceof String path && !path.isBlank()) {
      return path;
    }
    Object attr = exchange.getAttribute(GATEWAY_ORIGINAL_REQUEST_URL_ATTR);
    if (attr instanceof Set<?> uris && !uris.isEmpty()) {
      for (Object item : uris) {
        if (item instanceof URI uri) {
          String path = uri.getPath();
          if (path != null && !path.isBlank() && !path.startsWith("/fallback/")) {
            return path;
          }
        }
      }
    }
    return exchange.getRequest().getURI().getPath();
  }
}
