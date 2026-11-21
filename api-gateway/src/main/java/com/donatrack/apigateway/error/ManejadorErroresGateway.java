package com.donatrack.apigateway.error;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeoutException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.cloud.gateway.support.NotFoundException;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Manejador global de excepciones de {@code api-gateway} que serializa todos los errores
 * perimetrales (404, 413, 502, 503, 504, 500) bajo {@link RespuestaErrorGateway} sin exponer
 * trazas ni detalles internos de infraestructura.
 */
@Component
@Order(-2)
public class ManejadorErroresGateway implements ErrorWebExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(ManejadorErroresGateway.class);

  private final ObjectMapper objectMapper;

  public ManejadorErroresGateway(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  @Override
  public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
    ServerHttpResponse response = exchange.getResponse();
    if (response.isCommitted()) {
      return Mono.error(ex);
    }

    String path = exchange.getRequest().getURI().getPath();
    HttpStatusCode status = resolverEstado(ex);
    String mensaje = resolverMensaje(ex, status);

    if (status.is5xxServerError()) {
      log.warn("Error de gateway [{}] en {}: {}", status.value(), path, ex.getMessage());
    } else {
      log.debug("Respuesta de error [{}] en {}: {}", status.value(), path, ex.getMessage());
    }

    RespuestaErrorGateway cuerpo = status.value() == HttpStatus.SERVICE_UNAVAILABLE.value()
        ? RespuestaErrorGateway.servicioNoDisponible(null, mensaje, path)
        : RespuestaErrorGateway.simple(status, mensaje, path);

    response.setStatusCode(status);
    response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

    byte[] bytes = serializar(cuerpo);
    DataBuffer buffer = response.bufferFactory().wrap(bytes);
    return response.writeWith(Mono.just(buffer));
  }

  private HttpStatusCode resolverEstado(Throwable ex) {
    if (ex instanceof NotFoundException) {
      return HttpStatus.SERVICE_UNAVAILABLE;
    }
    if (ex instanceof CallNotPermittedException) {
      return HttpStatus.SERVICE_UNAVAILABLE;
    }
    if (ex instanceof TimeoutException || tieneCausa(ex, TimeoutException.class)) {
      return HttpStatus.GATEWAY_TIMEOUT;
    }
    if (ex instanceof ConnectException || tieneCausa(ex, ConnectException.class)) {
      return HttpStatus.SERVICE_UNAVAILABLE;
    }
    if (ex instanceof ResponseStatusException rse) {
      return rse.getStatusCode();
    }
    return HttpStatus.INTERNAL_SERVER_ERROR;
  }

  private String resolverMensaje(Throwable ex, HttpStatusCode status) {
    int code = status.value();
    if (code == HttpStatus.NOT_FOUND.value()) {
      return "La ruta solicitada no existe en el API Gateway.";
    }
    if (code == HttpStatus.PAYLOAD_TOO_LARGE.value()) {
      return "El tamaño de la solicitud supera el límite permitido para esta ruta.";
    }
    if (code == HttpStatus.SERVICE_UNAVAILABLE.value()) {
      return "El servicio solicitado no está disponible temporalmente. "
          + "Intentá nuevamente en unos instantes.";
    }
    if (code == HttpStatus.GATEWAY_TIMEOUT.value()) {
      return "El servicio tardó demasiado en responder. Intentá nuevamente.";
    }
    if (code == HttpStatus.BAD_GATEWAY.value()) {
      return "No se pudo obtener una respuesta válida del servicio destino.";
    }
    if (ex instanceof ResponseStatusException rse && status.is4xxClientError()) {
      String razon = rse.getReason();
      if (razon != null && !razon.isBlank()) {
        return razon;
      }
    }
    return "Ocurrió un error interno en el API Gateway.";
  }

  private boolean tieneCausa(Throwable ex, Class<? extends Throwable> tipo) {
    Throwable actual = ex.getCause();
    int profundidad = 0;
    while (actual != null && profundidad < 8) {
      if (tipo.isInstance(actual)) {
        return true;
      }
      actual = actual.getCause();
      profundidad++;
    }
    return false;
  }

  private byte[] serializar(RespuestaErrorGateway respuesta) {
    try {
      return this.objectMapper.writeValueAsBytes(respuesta);
    } catch (JsonProcessingException e) {
      String fallback = "{\"status\":" + respuesta.status()
          + ",\"error\":\"" + respuesta.error()
          + "\",\"message\":\"Error interno procesando la respuesta.\"}";
      return fallback.getBytes(StandardCharsets.UTF_8);
    }
  }
}
