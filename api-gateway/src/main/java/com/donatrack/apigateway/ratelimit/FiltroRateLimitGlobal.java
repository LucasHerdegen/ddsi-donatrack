package com.donatrack.apigateway.ratelimit;

import com.donatrack.apigateway.error.RespuestaErrorGateway;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import org.reactivestreams.Publisher;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.NettyWriteResponseFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.http.server.reactive.ServerHttpResponseDecorator;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class FiltroRateLimitGlobal implements GlobalFilter, Ordered {

  private static final String HEADER_RESTANTES = "X-Rate-Limit-Remaining";
  private static final String HEADER_RETRY_AFTER = "Retry-After";
  private static final String PREFIJO_ACTUATOR = "/actuator";
  private static final String PREFIJO_AUTH = "/api/auth";
  private static final String PREFIJO_GRPC = "/com.donatrack.logistica.grpc";

  private final ServicioRateLimitRedis servicioRateLimit;
  private final ClienteKeyResolver keyResolver;
  private final PropiedadesRateLimit propiedades;
  private final ObjectMapper objectMapper;

  public FiltroRateLimitGlobal(
      ServicioRateLimitRedis servicioRateLimit,
      ClienteKeyResolver keyResolver,
      PropiedadesRateLimit propiedades,
      ObjectMapper objectMapper) {
    this.servicioRateLimit = servicioRateLimit;
    this.keyResolver = keyResolver;
    this.propiedades = propiedades;
    this.objectMapper = objectMapper;
  }

  @Override
  public int getOrder() {
    return NettyWriteResponseFilter.WRITE_RESPONSE_FILTER_ORDER - 1;
  }

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    if (!this.propiedades.isHabilitado()) {
      return chain.filter(exchange);
    }

    String path = exchange.getRequest().getURI().getPath();
    if (path != null && (path.startsWith(PREFIJO_ACTUATOR) || path.startsWith(PREFIJO_GRPC))) {
      return chain.filter(exchange);
    }

    if (path != null && path.startsWith(PREFIJO_AUTH)) {
      return procesarRutaAuth(exchange, chain, path);
    }

    return procesarRutaGeneral(exchange, chain, path);
  }

  private Mono<Void> procesarRutaGeneral(
      ServerWebExchange exchange, GatewayFilterChain chain, String path) {
    String clave = this.keyResolver.resolverClaveGeneral(exchange);

    return this.servicioRateLimit.verificarRutaGeneral(clave)
        .flatMap(resultado -> {
          if (!resultado.permitido()) {
            return responderTooManyRequests(exchange.getResponse(), resultado, path);
          }
          exchange.getResponse().getHeaders().set(
              HEADER_RESTANTES, String.valueOf(resultado.restantes()));
          return chain.filter(exchange);
        });
  }

  private Mono<Void> procesarRutaAuth(
      ServerWebExchange exchange, GatewayFilterChain chain, String path) {
    String clave = this.keyResolver.resolverClaveAuth(exchange);

    return this.servicioRateLimit.verificarBloqueoAuth(clave)
        .flatMap(verificacion -> {
          if (!verificacion.permitido()) {
            return responderTooManyRequests(exchange.getResponse(), verificacion, path);
          }
          ServerHttpResponseDecorator respuestaDecorada =
              crearDecoradorRespuestaAuth(exchange.getResponse(), clave, path);
          ServerWebExchange exchangeMutado = exchange.mutate()
              .response(respuestaDecorada)
              .build();
          return chain.filter(exchangeMutado);
        });
  }

  private ServerHttpResponseDecorator crearDecoradorRespuestaAuth(
      ServerHttpResponse delegate, String clave, String path) {
    return new ServerHttpResponseDecorator(delegate) {
      @Override
      public Mono<Void> writeWith(Publisher<? extends DataBuffer> body) {
        HttpStatusCode statusCode = getStatusCode();
        boolean exitoso = statusCode != null && statusCode.is2xxSuccessful();

        return servicioRateLimit.registrarResultadoAuth(clave, exitoso)
            .flatMap(resultado -> {
              if (!resultado.permitido()) {
                return Flux.from(body)
                    .doOnNext(DataBufferUtils::release)
                    .then(escribirCuerpoBloqueoEnDecorador(this, resultado, path));
              }
              getHeaders().set(HEADER_RESTANTES, String.valueOf(resultado.restantes()));
              return super.writeWith(body);
            });
      }
    };
  }

  private Mono<Void> escribirCuerpoBloqueoEnDecorador(
      ServerHttpResponseDecorator decorador, ResultadoRateLimit resultado, String path) {
    decorador.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
    decorador.getHeaders().remove(HttpHeaders.CONTENT_LENGTH);
    decorador.getHeaders().setContentType(MediaType.APPLICATION_JSON);
    decorador.getHeaders().set(HEADER_RESTANTES, "0");
    decorador.getHeaders().set(
        HEADER_RETRY_AFTER, String.valueOf(resultado.reintentarEnSegundos()));

    byte[] bytes = serializarError(resultado, path);
    DataBuffer buffer = decorador.bufferFactory().wrap(bytes);
    return decorador.getDelegate().writeWith(Mono.just(buffer));
  }

  private Mono<Void> responderTooManyRequests(
      ServerHttpResponse response, ResultadoRateLimit resultado, String path) {
    response.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
    response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
    response.getHeaders().set(HEADER_RESTANTES, "0");
    response.getHeaders().set(
        HEADER_RETRY_AFTER, String.valueOf(resultado.reintentarEnSegundos()));

    byte[] bytes = serializarError(resultado, path);
    DataBuffer buffer = response.bufferFactory().wrap(bytes);
    return response.writeWith(Mono.just(buffer));
  }

  private byte[] serializarError(ResultadoRateLimit resultado, String path) {
    String mensaje = resultado.mensaje() != null
        ? resultado.mensaje()
        : "Demasiadas solicitudes. Intentá nuevamente más tarde.";
    RespuestaErrorGateway error = RespuestaErrorGateway.rateLimit(
        mensaje, path, resultado.reintentarEnSegundos());
    try {
      return this.objectMapper.writeValueAsBytes(error);
    } catch (JsonProcessingException e) {
      String mensajeSeguro = mensaje.replace("\"", "\\\"");
      String fallback = "{\"status\":429,\"error\":\"Too Many Requests\",\"message\":\""
          + mensajeSeguro + "\",\"retryAfterSeconds\":"
          + resultado.reintentarEnSegundos() + "}";
      return fallback.getBytes(StandardCharsets.UTF_8);
    }
  }
}
