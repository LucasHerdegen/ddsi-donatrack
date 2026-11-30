package com.donatrack.apigateway.resilience;

import static org.assertj.core.api.Assertions.assertThat;

import com.donatrack.apigateway.error.ManejadorErroresGateway;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.TimeoutException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.support.NotFoundException;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.test.StepVerifier;

@SpringBootTest(properties = {
    "eureka.client.enabled=false",
    "management.health.redis.enabled=false",
    "ratelimit.habilitado=false"
})
class ResilienceAndHardeningGatewayTest {

  @Autowired
  private ApplicationContext context;

  @Autowired
  private RouteLocator routeLocator;

  @Autowired
  private PropiedadesResilienciaGateway propiedadesResiliencia;

  @Test
  @DisplayName("Happy Path: Fallback retorna HTTP 503 JSON uniforme con headers seguros")
  void fallbackServicioRetorna503JsonUniformeConSecurityHeaders() {
    WebTestClient webClient = WebTestClient.bindToApplicationContext(this.context).build();

    webClient.get()
        .uri("/fallback/servicio-notificaciones")
        .header("X-Forwarded-Proto", "https")
        .exchange()
        .expectStatus().isEqualTo(HttpStatus.SERVICE_UNAVAILABLE)
        .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
        .expectHeader().valueEquals("X-Content-Type-Options", "nosniff")
        .expectHeader().valueEquals("X-Frame-Options", "DENY")
        .expectHeader().valueEquals("Referrer-Policy", "strict-origin-when-cross-origin")
        .expectHeader().exists("Permissions-Policy")
        .expectHeader().exists("Strict-Transport-Security")
        .expectBody()
        .jsonPath("$.status").isEqualTo(503)
        .jsonPath("$.error").isEqualTo("Service Unavailable")
        .jsonPath("$.service").isEqualTo("servicio-notificaciones")
        .jsonPath("$.degraded").isEqualTo(true)
        .jsonPath("$.timestamp").exists();
  }

  @Test
  @DisplayName("Hardening: /actuator/gateway no esta expuesto y retorna 404 JSON uniforme")
  void actuatorGatewayNoEstaExpuesto() {
    WebTestClient webClient = WebTestClient.bindToApplicationContext(this.context).build();

    webClient.get()
        .uri("/actuator/gateway/routes")
        .exchange()
        .expectStatus().isNotFound()
        .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
        .expectHeader().valueEquals("X-Content-Type-Options", "nosniff")
        .expectBody()
        .jsonPath("$.status").isEqualTo(404)
        .jsonPath("$.path").isEqualTo("/actuator/gateway/routes");
  }

  @Test
  @DisplayName("Hardening: discovery.locator deshabilitado bloquea rutas automaticas por serviceId")
  void discoveryLocatorDeshabilitadoBloqueaRutasAutomaticas() {
    WebTestClient webClient = WebTestClient.bindToApplicationContext(this.context).build();

    webClient.get()
        .uri("/servicio-donaciones/actuator/health")
        .exchange()
        .expectStatus().isNotFound()
        .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
        .expectBody()
        .jsonPath("$.status").isEqualTo(404);
  }

  @Test
  @DisplayName("Resiliencia: Rutas REST tienen RequestSize y CircuitBreaker sin afectar gRPC")
  void rutasRestTienenFiltrosDeResilienciaSinAfectarGrpc() {
    List<Route> routes = this.routeLocator.getRoutes().collectList().block();
    assertThat(routes).isNotNull();

    assertThat(this.propiedadesResiliencia.getUploadTimeoutSeconds()).isEqualTo(45L);

    for (Route route : routes) {
      String filtros = route.getFilters().toString();
      if ("servicio-logistica-grpc".equals(route.getId())) {
        assertThat(filtros).doesNotContain("CircuitBreaker");
        assertThat(filtros).doesNotContain("RequestSize");
      } else {
        assertThat(filtros)
            .as("Ruta %s debe tener filtro RequestSize", route.getId())
            .contains("RequestSize");
        assertThat(filtros)
            .as("Ruta %s debe tener filtro CircuitBreaker", route.getId())
            .contains("CircuitBreaker");
      }
      if ("servicio-donaciones-uploads".equals(route.getId())
          || "servicio-logistica-uploads".equals(route.getId())) {
        assertThat(route.getMetadata().get("response-timeout")).isEqualTo("45000");
        assertThat(filtros).contains("-uploads");
      }
    }
  }

  @Test
  @DisplayName("Resiliencia: Ruta publica sin instancia en Eureka degrada via CircuitBreaker a 503")
  void rutaPublicaSinInstanciaEurekaDegradaConFallback503() {
    WebTestClient webClient = WebTestClient.bindToApplicationContext(this.context).build();

    webClient.get()
        .uri("/api/categorias")
        .exchange()
        .expectStatus().isEqualTo(HttpStatus.SERVICE_UNAVAILABLE)
        .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
        .expectBody()
        .jsonPath("$.status").isEqualTo(503)
        .jsonPath("$.service").isEqualTo("servicio-donaciones")
        .jsonPath("$.degraded").isEqualTo(true);
  }

  @Test
  @DisplayName("Resiliencia: CircuitBreaker abierto preserva path externo en respuesta 503")
  void circuitBreakerAbiertoPreservaRutaOriginalEnFallback503() {
    WebTestClient webClient = WebTestClient.bindToApplicationContext(this.context).build();

    for (int i = 0; i < 7; i++) {
      webClient.get()
          .uri("/api/categorias")
          .exchange()
          .expectStatus().isEqualTo(HttpStatus.SERVICE_UNAVAILABLE)
          .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
          .expectBody()
          .jsonPath("$.status").isEqualTo(503)
          .jsonPath("$.service").isEqualTo("servicio-donaciones")
          .jsonPath("$.degraded").isEqualTo(true)
          .jsonPath("$.path").isEqualTo("/api/categorias");
    }
  }

  @Test
  @DisplayName("Failing Path: ManejadorErroresGateway mapea 503, 504, 413 y oculta trazas en 500")
  void manejadorErroresGatewayMapeaExcepcionesSinFiltrarDetalles() {
    ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
    ManejadorErroresGateway handler = new ManejadorErroresGateway(mapper);

    MockServerWebExchange ex503 = MockServerWebExchange.from(
        MockServerHttpRequest.get("/api/donaciones").build());
    StepVerifier.create(handler.handle(ex503, new NotFoundException("no instance")))
        .verifyComplete();
    assertThat(ex503.getResponse().getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    assertThat(leerCuerpo(ex503)).contains("\"degraded\":true");

    MockServerWebExchange ex504 = MockServerWebExchange.from(
        MockServerHttpRequest.get("/api/donaciones").build());
    StepVerifier.create(handler.handle(ex504, new TimeoutException("read timeout")))
        .verifyComplete();
    assertThat(ex504.getResponse().getStatusCode()).isEqualTo(HttpStatus.GATEWAY_TIMEOUT);

    MockServerWebExchange ex413 = MockServerWebExchange.from(
        MockServerHttpRequest.post("/api/camiones").build());
    StepVerifier.create(handler.handle(
            ex413, new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "too large")))
        .verifyComplete();
    assertThat(ex413.getResponse().getStatusCode()).isEqualTo(HttpStatus.PAYLOAD_TOO_LARGE);

    MockServerWebExchange ex500 = MockServerWebExchange.from(
        MockServerHttpRequest.get("/api/donaciones").build());
    StepVerifier.create(handler.handle(ex500, new RuntimeException("jdbc:mysql://secret-internal")))
        .verifyComplete();
    assertThat(ex500.getResponse().getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    String body500 = leerCuerpo(ex500);
    assertThat(body500).contains("\"status\":500");
    assertThat(body500).doesNotContain("secret-internal");
  }

  private String leerCuerpo(MockServerWebExchange exchange) {
    return DataBufferUtils.join(exchange.getResponse().getBody())
        .map(buffer -> {
          byte[] bytes = new byte[buffer.readableByteCount()];
          buffer.read(bytes);
          DataBufferUtils.release(buffer);
          return new String(bytes, StandardCharsets.UTF_8);
        })
        .block();
  }
}
