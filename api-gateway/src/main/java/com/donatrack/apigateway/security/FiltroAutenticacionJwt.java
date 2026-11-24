package com.donatrack.apigateway.security;

import com.donatrack.apigateway.error.RespuestaErrorGateway;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Filtro global de autenticación perimetral JWT (Defensa en Profundidad).
 * Valida firma, expiración y tipo de token en el borde antes de enrutar hacia los microservicios,
 * preservando el header {@code Authorization} para la validación y autorización fina (RBAC/dominio)
 * en cada servicio destino.
 */
@Component
public class FiltroAutenticacionJwt implements GlobalFilter, Ordered {

  private final PropiedadesJwtGateway propiedades;
  private final ValidadorJwtGateway validadorJwt;
  private final PoliticaRutasPublicas politicaRutasPublicas;
  private final ObjectMapper objectMapper;

  public FiltroAutenticacionJwt(
      PropiedadesJwtGateway propiedades,
      ValidadorJwtGateway validadorJwt,
      PoliticaRutasPublicas politicaRutasPublicas,
      ObjectMapper objectMapper) {
    this.propiedades = propiedades;
    this.validadorJwt = validadorJwt;
    this.politicaRutasPublicas = politicaRutasPublicas;
    this.objectMapper = objectMapper;
  }

  @Override
  public int getOrder() {
    // Ejecuta luego de FiltroRateLimitGlobal (-2) y antes de RouteToRequestUrlFilter (10000)
    return 0;
  }

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    if (!this.propiedades.isHabilitado()) {
      return chain.filter(exchange);
    }

    HttpMethod method = exchange.getRequest().getMethod();
    String path = exchange.getRequest().getURI().getPath();
    if (this.politicaRutasPublicas.esRutaPublica(
        method, path, exchange.getRequest().getQueryParams())) {
      return chain.filter(exchange);
    }

    ResultadoValidacionJwt resultado = this.validadorJwt.validarExchange(exchange);
    if (!resultado.valido()) {
      return responderNoAutorizado(exchange.getResponse(), resultado.motivoRechazo(), path);
    }

    return chain.filter(exchange);
  }

  private Mono<Void> responderNoAutorizado(
      ServerHttpResponse response, String motivo, String path) {
    response.setStatusCode(HttpStatus.UNAUTHORIZED);
    response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
    response.getHeaders().set(HttpHeaders.WWW_AUTHENTICATE, "Bearer");

    String mensaje = (motivo != null && !motivo.isBlank())
        ? motivo
        : "Credenciales ausentes o inválidas.";
    RespuestaErrorGateway error =
        RespuestaErrorGateway.simple(HttpStatus.UNAUTHORIZED, mensaje, path);

    byte[] bytes = serializar(error);
    DataBuffer buffer = response.bufferFactory().wrap(bytes);
    return response.writeWith(Mono.just(buffer));
  }

  private byte[] serializar(RespuestaErrorGateway error) {
    try {
      return this.objectMapper.writeValueAsBytes(error);
    } catch (JsonProcessingException e) {
      String fallback = "{\"status\":401,\"error\":\"Unauthorized\","
          + "\"message\":\"Credenciales ausentes o inválidas.\"}";
      return fallback.getBytes(StandardCharsets.UTF_8);
    }
  }
}
