package com.donatrack.apigateway.routing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.GATEWAY_REQUEST_URL_ATTR;

import com.donatrack.apigateway.config.GrpcWebH2cRoutingFilter;
import com.donatrack.apigateway.ratelimit.ClienteKeyResolver;
import com.donatrack.apigateway.ratelimit.FiltroRateLimitGlobal;
import com.donatrack.apigateway.ratelimit.PropiedadesRateLimit;
import com.donatrack.apigateway.ratelimit.ServicioRateLimitRedis;
import com.donatrack.apigateway.security.PropiedadesCorsGateway;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.netty.buffer.Unpooled;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.netty.DisposableServer;
import reactor.netty.http.HttpProtocol;
import reactor.netty.http.client.HttpClient;
import reactor.netty.http.server.HttpServer;

@SpringBootTest(properties = {
    "eureka.client.enabled=false",
    "management.health.redis.enabled=false",
    "ratelimit.habilitado=false"
})
class GrpcGatewayRoutingTest {

  @Autowired
  private RouteLocator routeLocator;

  @Autowired
  private PropiedadesCorsGateway propiedadesCors;

  @Autowired
  private ApplicationContext context;

  @Autowired
  private GrpcWebH2cRoutingFilter grpcWebH2cRoutingFilter;

  @Test
  @DisplayName("Ruta gRPC servicio-logistica-grpc esta registrada con predicado y URI hacia Eureka")
  void testRutaGrpcRegistradaCorrectamente() {
    List<Route> routes = this.routeLocator.getRoutes().collectList().block();
    assertThat(routes).isNotNull();

    Route grpcRoute = routes.stream()
        .filter(r -> "servicio-logistica-grpc".equals(r.getId()))
        .findFirst()
        .orElseThrow(() -> new AssertionError("Ruta servicio-logistica-grpc no encontrada"));

    assertThat(grpcRoute.getUri()).isEqualTo(URI.create("lb://servicio-logistica-grpc"));
    assertThat(grpcRoute.getPredicate().toString())
        .contains("/com.donatrack.logistica.grpc.**");
  }

  @Test
  @DisplayName("Rutas REST preexistentes y de carga de archivos permanecen intactas y ordenadas")
  void testRutasRestPreexistentesIntactas() {
    List<Route> routes = this.routeLocator.getRoutes().collectList().block();
    assertThat(routes).isNotNull();

    List<String> routeIds = routes.stream().map(Route::getId).toList();
    assertThat(routeIds).contains(
        "servicio-autenticacion",
        "servicio-notificaciones",
        "servicio-logistica-uploads",
        "servicio-logistica",
        "servicio-incentivos",
        "servicio-donaciones-uploads",
        "servicio-donaciones",
        "servicio-logistica-grpc"
    );
    assertThat(routeIds.indexOf("servicio-incentivos"))
        .isLessThan(routeIds.indexOf("servicio-donaciones"));
    assertThat(routeIds.indexOf("servicio-donaciones-uploads"))
        .isLessThan(routeIds.indexOf("servicio-donaciones"));
    assertThat(routeIds.indexOf("servicio-logistica-uploads"))
        .isLessThan(routeIds.indexOf("servicio-logistica"));
  }

  @Test
  @DisplayName("CORS unificado permite origenes configurados para gRPC-Web y rechaza origenes ajenos")
  void testConfiguracionGlobalCorsYPreflightGrpcWeb() {
    assertThat(this.propiedadesCors.getAllowedOrigins())
        .contains("http://localhost:8085", "http://127.0.0.1:8085");

    WebTestClient webClient = WebTestClient.bindToApplicationContext(this.context)
        .configureClient()
        .baseUrl("http://localhost:8086")
        .build();

    webClient.options()
        .uri("/com.donatrack.logistica.grpc.CamionTrackingService/SeguirCamiones")
        .header(HttpHeaders.ORIGIN, "http://localhost:8085")
        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "content-type,x-grpc-web,x-user-agent")
        .exchange()
        .expectStatus().isOk()
        .expectHeader().valueEquals(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:8085")
        .expectHeader().value(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS,
            methods -> assertThat(methods).contains("POST"))
        .expectHeader().value(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS,
            headers -> assertThat(headers.toLowerCase()).contains("x-grpc-web"));

    webClient.options()
        .uri("/com.donatrack.logistica.grpc.CamionTrackingService/SeguirCamiones")
        .header(HttpHeaders.ORIGIN, "https://origen-no-autorizado.example.com")
        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
        .exchange()
        .expectStatus().isForbidden();
  }

  @Test
  @DisplayName("Rutas gRPC quedan exentas del limitador general de peticiones")
  void testRutasGrpcBypassRateLimit() {
    ServicioRateLimitRedis servicioRateLimit = mock(ServicioRateLimitRedis.class);
    ClienteKeyResolver keyResolver = mock(ClienteKeyResolver.class);
    PropiedadesRateLimit propiedades = new PropiedadesRateLimit();
    propiedades.setHabilitado(true);

    FiltroRateLimitGlobal filtro = new FiltroRateLimitGlobal(
        servicioRateLimit, keyResolver, propiedades, new ObjectMapper());

    MockServerHttpRequest request = MockServerHttpRequest
        .post("/com.donatrack.logistica.grpc.CamionTrackingService/SeguirCamiones")
        .build();
    MockServerWebExchange exchange = MockServerWebExchange.from(request);

    GatewayFilterChain chain = mock(GatewayFilterChain.class);
    when(chain.filter(exchange)).thenReturn(Mono.empty());

    filtro.filter(exchange, chain).block();

    verify(chain).filter(exchange);
    verify(servicioRateLimit, never()).verificarRutaGeneral(anyString());
  }

  @Test
  @DisplayName("Puente gRPC-Web a HTTP/2 H2C transmite frames de datos y trailer 0x80")
  void testPuenteGrpcWebAH2cStreaming() {
    byte[] grpcFrame1 = new byte[] {0x00, 0x00, 0x00, 0x00, 0x03, 0x0A, 0x01, 'A'};
    byte[] grpcFrame2 = new byte[] {0x00, 0x00, 0x00, 0x00, 0x03, 0x0A, 0x01, 'B'};

    DisposableServer mockH2cBackend = HttpServer.create()
        .host("127.0.0.1")
        .port(0)
        .protocol(HttpProtocol.H2C)
        .handle((req, res) -> res
            .status(200)
            .header(HttpHeaders.CONTENT_TYPE, "application/grpc")
            .trailerHeaders(trailers -> trailers.set("grpc-status", "0"))
            .send(Flux.just(
                Unpooled.wrappedBuffer(grpcFrame1),
                Unpooled.wrappedBuffer(grpcFrame2))))
        .bindNow();

    try {
      int port = mockH2cBackend.port();
      byte[] emptyGrpcRequest = new byte[] {0x00, 0x00, 0x00, 0x00, 0x00};

      MockServerHttpRequest webRequest = MockServerHttpRequest
          .post("/com.donatrack.logistica.grpc.CamionTrackingService/SeguirCamiones")
          .header(HttpHeaders.CONTENT_TYPE, "application/grpc-web+proto")
          .header("x-grpc-web", "1")
          .body(Flux.just(new DefaultDataBufferFactory()
              .wrap(emptyGrpcRequest)));

      MockServerWebExchange exchange = MockServerWebExchange.from(webRequest);
      exchange.getAttributes().put(
          GATEWAY_REQUEST_URL_ATTR,
          URI.create("http://127.0.0.1:" + port
              + "/com.donatrack.logistica.grpc.CamionTrackingService/SeguirCamiones"));

      GatewayFilterChain chain = mock(GatewayFilterChain.class);
      this.grpcWebH2cRoutingFilter.filter(exchange, chain).block();

      assertThat(exchange.getResponse().getHeaders().getFirst(HttpHeaders.CONTENT_TYPE))
          .isEqualTo("application/grpc-web+proto");

      byte[] responseBytes = DataBufferUtils.join(exchange.getResponse().getBody())
          .map(buf -> {
            byte[] arr = new byte[buf.readableByteCount()];
            buf.read(arr);
            DataBufferUtils.release(buf);
            return arr;
          })
          .block();

      assertThat(responseBytes).isNotNull();
      // 8 bytes frame1 + 8 bytes frame2 + 5 bytes cabecera trailer (0x80) + payload trailer
      assertThat(responseBytes.length).isGreaterThan(16 + 5);
      assertThat(responseBytes[0]).isEqualTo((byte) 0x00);
      assertThat(responseBytes[7]).isEqualTo((byte) 'A');
      assertThat(responseBytes[8]).isEqualTo((byte) 0x00);
      assertThat(responseBytes[15]).isEqualTo((byte) 'B');
      assertThat(responseBytes[16]).isEqualTo((byte) 0x80);

      String trailerStr = new String(
          responseBytes, 21, responseBytes.length - 21, StandardCharsets.UTF_8);
      assertThat(trailerStr).contains("grpc-status: 0");
    } finally {
      mockH2cBackend.disposeNow();
    }
  }

  @Test
  @DisplayName("Si instancia gRPC no esta resuelta en Eureka devuelve grpc-status 14 UNAVAILABLE")
  void testInstanciaNoResueltaDevuelveUnavailable() {
    MockServerHttpRequest webRequest = MockServerHttpRequest
        .post("/com.donatrack.logistica.grpc.CamionTrackingService/SeguirCamiones")
        .header(HttpHeaders.CONTENT_TYPE, "application/grpc-web+proto")
        .header("x-grpc-web", "1")
        .build();

    MockServerWebExchange exchange = MockServerWebExchange.from(webRequest);
    exchange.getAttributes().put(
        GATEWAY_REQUEST_URL_ATTR,
        URI.create("lb://servicio-logistica-grpc/com.donatrack.logistica.grpc.CamionTrackingService/SeguirCamiones"));

    GatewayFilterChain chain = mock(GatewayFilterChain.class);
    this.grpcWebH2cRoutingFilter.filter(exchange, chain).block();

    assertThat(exchange.getResponse().getHeaders().getFirst("grpc-status")).isEqualTo("14");
  }

  @Test
  @DisplayName("Cliente HttpClient por defecto de Spring Cloud Gateway sigue usando HTTP/1.1 para rutas REST")
  void testClienteHttpPorDefectoSigueUsandoHttp11ParaRest() {
    HttpClient defaultHttpClient =
        this.context.getBean(HttpClient.class);
    assertThat(defaultHttpClient).isNotNull();

    DisposableServer mockHttp11Backend = HttpServer.create()
        .host("127.0.0.1")
        .port(0)
        .protocol(HttpProtocol.HTTP11)
        .handle((req, res) -> res
            .status(200)
            .header(HttpHeaders.CONTENT_TYPE, "application/json")
            .sendString(Mono.just("{\"ok\":true}")))
        .bindNow();

    try {
      String body = defaultHttpClient
          .get()
          .uri("http://127.0.0.1:" + mockHttp11Backend.port() + "/api/donaciones/segmentadas")
          .responseSingle((res, buf) -> buf.asString(StandardCharsets.UTF_8))
          .block();
      assertThat(body).isEqualTo("{\"ok\":true}");
    } finally {
      mockHttp11Backend.disposeNow();
    }
  }
}
