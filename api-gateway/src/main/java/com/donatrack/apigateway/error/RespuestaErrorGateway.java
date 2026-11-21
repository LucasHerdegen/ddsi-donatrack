package com.donatrack.apigateway.error;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

/**
 * Contrato JSON uniforme para todas las respuestas de error generadas por {@code api-gateway}
 * (401, 404, 413, 429, 502, 503, 504 y fallbacks de Circuit Breaker).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record RespuestaErrorGateway(
    int status,
    String error,
    String message,
    String path,
    String service,
    Boolean degraded,
    Long retryAfterSeconds,
    Instant timestamp) {

  public static RespuestaErrorGateway simple(
      HttpStatusCode statusCode, String message, String path) {
    return new RespuestaErrorGateway(
        statusCode.value(),
        resolverRazon(statusCode),
        message,
        path,
        null,
        null,
        null,
        Instant.now());
  }

  public static RespuestaErrorGateway rateLimit(
      String message, String path, long retryAfterSeconds) {
    return new RespuestaErrorGateway(
        HttpStatus.TOO_MANY_REQUESTS.value(),
        HttpStatus.TOO_MANY_REQUESTS.getReasonPhrase(),
        message,
        path,
        null,
        null,
        retryAfterSeconds,
        Instant.now());
  }

  public static RespuestaErrorGateway servicioNoDisponible(
      String servicio, String message, String path) {
    return new RespuestaErrorGateway(
        HttpStatus.SERVICE_UNAVAILABLE.value(),
        HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase(),
        message,
        path,
        servicio,
        Boolean.TRUE,
        null,
        Instant.now());
  }

  private static String resolverRazon(HttpStatusCode statusCode) {
    HttpStatus resolved = HttpStatus.resolve(statusCode.value());
    return resolved != null ? resolved.getReasonPhrase() : "Error";
  }
}
