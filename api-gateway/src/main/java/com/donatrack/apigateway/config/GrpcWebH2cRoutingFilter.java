package com.donatrack.apigateway.config;

import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.GATEWAY_REQUEST_URL_ATTR;
import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.isAlreadyRouted;
import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.setAlreadyRouted;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelOption;
import io.netty.handler.codec.http.EmptyHttpHeaders;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.netty.http.HttpProtocol;
import reactor.netty.http.client.HttpClient;
import reactor.netty.http.client.HttpClientResponse;

/**
 * Filtro de enrutamiento gRPC y puente gRPC-Web sobre HTTP/2 Prior Knowledge (H2C).
 *
 * <p>Se ejecuta despues de {@code ReactiveLoadBalancerClientFilter} (que resuelve
 * {@code lb://servicio-logistica-grpc} mediante Eureka Service Registry) y antes de
 * {@code NettyRoutingFilter}, enrutando llamadas gRPC-Web del navegador y llamadas
 * gRPC nativas hacia el servidor Netty gRPC de {@code servicio-logistica} sin
 * alterar las rutas HTTP/1.1 REST existentes.</p>
 */
@Component
public class GrpcWebH2cRoutingFilter implements GlobalFilter, Ordered {

  private static final Logger log = LoggerFactory.getLogger(GrpcWebH2cRoutingFilter.class);

  public static final String GRPC_PATH_PREFIX = "/com.donatrack.logistica.grpc.";
  private static final String HEADER_GRPC_STATUS = "grpc-status";
  private static final String HEADER_GRPC_MESSAGE = "grpc-message";
  private static final String HEADER_GRPC_TIMEOUT = "grpc-timeout";
  private static final String HEADER_X_GRPC_WEB = "x-grpc-web";
  private static final String STATUS_OK = "0";
  private static final String STATUS_UNAVAILABLE = "14";
  private static final byte GRPC_WEB_TRAILER_FLAG = (byte) 0x80;

  private final HttpClient grpcH2cHttpClient;

  @Autowired
  public GrpcWebH2cRoutingFilter() {
    this(HttpClient.create()
        .protocol(HttpProtocol.H2C)
        .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000));
  }

  GrpcWebH2cRoutingFilter(HttpClient grpcH2cHttpClient) {
    this.grpcH2cHttpClient = grpcH2cHttpClient;
  }

  @Override
  public int getOrder() {
    // Ejecuta luego de ReactiveLoadBalancerClientFilter (10150) y antes de NettyRoutingFilter
    return Ordered.LOWEST_PRECEDENCE - 10;
  }

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    ServerHttpRequest request = exchange.getRequest();
    String path = request.getURI().getPath();

    if (path == null
        || !path.startsWith(GRPC_PATH_PREFIX)
        || isAlreadyRouted(exchange)
        || HttpMethod.OPTIONS.equals(request.getMethod())) {
      return chain.filter(exchange);
    }

    URI targetUri = exchange.getAttribute(GATEWAY_REQUEST_URL_ATTR);
    if (targetUri == null || "lb".equalsIgnoreCase(targetUri.getScheme())) {
      setAlreadyRouted(exchange);
      return responderServicioNoDisponible(
          exchange, esPeticionGrpcWeb(request), esPeticionGrpcWebText(request),
          "Instancia servicio-logistica-grpc no encontrada en Service Registry");
    }

    setAlreadyRouted(exchange);

    final boolean grpcWeb = esPeticionGrpcWeb(request);
    final boolean grpcWebText = esPeticionGrpcWebText(request);
    final String authorization = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
    final String grpcTimeout = request.getHeaders().getFirst(HEADER_GRPC_TIMEOUT);

    Mono<byte[]> bodyBytesMono = DataBufferUtils.join(request.getBody())
        .map(dataBuffer -> {
          byte[] bytes = new byte[dataBuffer.readableByteCount()];
          dataBuffer.read(bytes);
          DataBufferUtils.release(dataBuffer);
          return grpcWebText ? decodificarBase64Seguro(bytes) : bytes;
        })
        .defaultIfEmpty(new byte[0]);

    return bodyBytesMono.flatMap(requestPayload ->
        this.grpcH2cHttpClient
            .headers(headers -> {
              headers.set(HttpHeaders.CONTENT_TYPE, "application/grpc");
              headers.set("te", "trailers");
              if (authorization != null && !authorization.isBlank()) {
                headers.set(HttpHeaders.AUTHORIZATION, authorization);
              }
              if (grpcTimeout != null && !grpcTimeout.isBlank()) {
                headers.set(HEADER_GRPC_TIMEOUT, grpcTimeout);
              }
            })
            .post()
            .uri(targetUri)
            .send(Mono.fromSupplier(() -> Unpooled.wrappedBuffer(requestPayload)))
            .responseConnection((res, conn) -> escribirRespuestaStreaming(
                exchange, res, conn.inbound().receive(), grpcWeb, grpcWebText))
            .then()
    ).onErrorResume(ex -> {
      log.warn("Error enrutando llamada gRPC hacia {}: {}", targetUri, ex.getMessage());
      if (exchange.getResponse().isCommitted()) {
        return Mono.empty();
      }
      return responderServicioNoDisponible(
          exchange, grpcWeb, grpcWebText,
          "No se pudo conectar con servicio-logistica-grpc");
    });
  }

  private Mono<Void> escribirRespuestaStreaming(
      ServerWebExchange exchange,
      HttpClientResponse upstreamResponse,
      Flux<ByteBuf> inboundBody,
      boolean grpcWeb,
      boolean grpcWebText) {

    ServerHttpResponse clientResponse = exchange.getResponse();
    clientResponse.setStatusCode(HttpStatus.OK);
    clientResponse.getHeaders().remove(HttpHeaders.CONTENT_LENGTH);
    clientResponse.getHeaders().set(HttpHeaders.CACHE_CONTROL, "no-cache, no-transform");

    if (grpcWeb) {
      clientResponse.getHeaders().set(
          HttpHeaders.CONTENT_TYPE,
          grpcWebText ? "application/grpc-web-text+proto" : "application/grpc-web+proto");
    } else {
      clientResponse.getHeaders().set(HttpHeaders.CONTENT_TYPE, "application/grpc");
    }

    String initialGrpcStatus = upstreamResponse.responseHeaders().get(HEADER_GRPC_STATUS);
    String initialGrpcMessage = upstreamResponse.responseHeaders().get(HEADER_GRPC_MESSAGE);
    if (initialGrpcStatus != null) {
      clientResponse.getHeaders().set(HEADER_GRPC_STATUS, initialGrpcStatus);
    }
    if (initialGrpcMessage != null) {
      clientResponse.getHeaders().set(HEADER_GRPC_MESSAGE, initialGrpcMessage);
    }

    Flux<DataBuffer> dataFrames = inboundBody
        .map(byteBuf -> {
          byte[] bytes = new byte[byteBuf.readableBytes()];
          byteBuf.getBytes(byteBuf.readerIndex(), bytes);
          byte[] out = grpcWebText ? Base64.getEncoder().encode(bytes) : bytes;
          return clientResponse.bufferFactory().wrap(out);
        });

    if (!grpcWeb) {
      return clientResponse.writeAndFlushWith(dataFrames.map(Mono::just));
    }

    Mono<DataBuffer> trailerFrame = upstreamResponse.trailerHeaders()
        .defaultIfEmpty(EmptyHttpHeaders.INSTANCE)
        .map(trailers -> {
          String finalStatus = trailers.get(HEADER_GRPC_STATUS);
          if (finalStatus == null) {
            finalStatus = initialGrpcStatus != null ? initialGrpcStatus : STATUS_OK;
          }
          String finalMessage = trailers.get(HEADER_GRPC_MESSAGE);
          if (finalMessage == null) {
            finalMessage = initialGrpcMessage;
          }
          byte[] rawTrailerFrame = construirFrameTrailerGrpcWeb(finalStatus, finalMessage);
          byte[] encodedTrailer = grpcWebText
              ? Base64.getEncoder().encode(rawTrailerFrame)
              : rawTrailerFrame;
          return clientResponse.bufferFactory().wrap(encodedTrailer);
        });

    Flux<DataBuffer> fullStream = dataFrames.concatWith(trailerFrame);
    return clientResponse.writeAndFlushWith(fullStream.map(Mono::just));
  }

  private Mono<Void> responderServicioNoDisponible(
      ServerWebExchange exchange,
      boolean grpcWeb,
      boolean grpcWebText,
      String mensaje) {

    ServerHttpResponse response = exchange.getResponse();
    response.setStatusCode(HttpStatus.OK);
    response.getHeaders().remove(HttpHeaders.CONTENT_LENGTH);
    response.getHeaders().set(HEADER_GRPC_STATUS, STATUS_UNAVAILABLE);
    String encodedMsg = URLEncoder.encode(mensaje, StandardCharsets.UTF_8).replace("+", "%20");
    response.getHeaders().set(HEADER_GRPC_MESSAGE, encodedMsg);

    if (!grpcWeb) {
      response.getHeaders().set(HttpHeaders.CONTENT_TYPE, "application/grpc");
      return response.setComplete();
    }

    response.getHeaders().set(
        HttpHeaders.CONTENT_TYPE,
        grpcWebText ? "application/grpc-web-text+proto" : "application/grpc-web+proto");
    byte[] rawTrailerFrame = construirFrameTrailerGrpcWeb(STATUS_UNAVAILABLE, encodedMsg);
    byte[] out = grpcWebText ? Base64.getEncoder().encode(rawTrailerFrame) : rawTrailerFrame;
    DataBuffer buffer = response.bufferFactory().wrap(out);
    return response.writeAndFlushWith(Mono.just(Mono.just(buffer)));
  }

  public static byte[] construirFrameTrailerGrpcWeb(String grpcStatus, String grpcMessage) {
    String statusSeguro = (grpcStatus == null || grpcStatus.isBlank()) ? STATUS_OK : grpcStatus;
    StringBuilder sb = new StringBuilder();
    sb.append(HEADER_GRPC_STATUS).append(": ").append(statusSeguro).append("\r\n");
    if (grpcMessage != null && !grpcMessage.isBlank()) {
      sb.append(HEADER_GRPC_MESSAGE).append(": ").append(grpcMessage).append("\r\n");
    }
    byte[] payload = sb.toString().getBytes(StandardCharsets.UTF_8);
    int len = payload.length;
    byte[] frame = new byte[5 + len];
    frame[0] = GRPC_WEB_TRAILER_FLAG;
    frame[1] = (byte) ((len >>> 24) & 0xFF);
    frame[2] = (byte) ((len >>> 16) & 0xFF);
    frame[3] = (byte) ((len >>> 8) & 0xFF);
    frame[4] = (byte) (len & 0xFF);
    System.arraycopy(payload, 0, frame, 5, len);
    return frame;
  }

  private static boolean esPeticionGrpcWeb(ServerHttpRequest request) {
    String contentType = request.getHeaders().getFirst(HttpHeaders.CONTENT_TYPE);
    if (contentType != null
        && contentType.toLowerCase(Locale.ROOT).startsWith("application/grpc-web")) {
      return true;
    }
    String xGrpcWeb = request.getHeaders().getFirst(HEADER_X_GRPC_WEB);
    return "1".equals(xGrpcWeb);
  }

  private static boolean esPeticionGrpcWebText(ServerHttpRequest request) {
    String contentType = request.getHeaders().getFirst(HttpHeaders.CONTENT_TYPE);
    return contentType != null
        && contentType.toLowerCase(Locale.ROOT).startsWith("application/grpc-web-text");
  }

  private static byte[] decodificarBase64Seguro(byte[] input) {
    if (input == null || input.length == 0) {
      return new byte[0];
    }
    try {
      String limpio = new String(input, StandardCharsets.US_ASCII).replaceAll("\\s+", "");
      return Base64.getDecoder().decode(limpio);
    } catch (IllegalArgumentException e) {
      return input;
    }
  }
}

