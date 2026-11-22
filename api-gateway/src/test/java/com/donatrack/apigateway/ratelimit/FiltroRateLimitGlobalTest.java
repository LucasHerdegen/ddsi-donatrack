package com.donatrack.apigateway.ratelimit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.apigateway.security.PropiedadesJwtGateway;
import com.donatrack.apigateway.security.ValidadorJwtGateway;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class FiltroRateLimitGlobalTest {

  @Mock
  private ServicioRateLimitRedis servicioRateLimit;

  @Mock
  private GatewayFilterChain filterChain;

  private FiltroRateLimitGlobal filtro;

  @BeforeEach
  void setUp() {
    ValidadorJwtGateway validadorJwt = new ValidadorJwtGateway(new PropiedadesJwtGateway());
    ClienteKeyResolver keyResolver = new ClienteKeyResolver(validadorJwt);
    PropiedadesRateLimit propiedades = new PropiedadesRateLimit();
    propiedades.setHabilitado(true);
    ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    this.filtro = new FiltroRateLimitGlobal(
        this.servicioRateLimit, keyResolver, propiedades, objectMapper);
  }

  @Test
  @DisplayName("Happy Path: Endpoint /actuator/health queda excluido del Rate Limiting")
  void filtroExcluyeActuatorHealth() {
    MockServerHttpRequest request = MockServerHttpRequest.get("/actuator/health").build();
    MockServerWebExchange exchange = MockServerWebExchange.from(request);
    when(this.filterChain.filter(exchange)).thenReturn(Mono.empty());

    StepVerifier.create(this.filtro.filter(exchange, this.filterChain))
        .verifyComplete();

    verify(this.servicioRateLimit, never()).verificarRutaGeneral(anyString());
    verify(this.servicioRateLimit, never()).verificarBloqueoAuth(anyString());
  }

  @Test
  @DisplayName("Happy Path: Ruta general permitida agrega cabecera X-Rate-Limit-Remaining")
  void filtroPermiteRutaGeneralYAgregaHeader() {
    MockServerHttpRequest request = MockServerHttpRequest.get("/api/donaciones")
        .header("X-Forwarded-For", "181.20.30.40")
        .build();
    MockServerWebExchange exchange = MockServerWebExchange.from(request);

    when(this.servicioRateLimit.verificarRutaGeneral("ip:181.20.30.40"))
        .thenReturn(Mono.just(new ResultadoRateLimit(true, 99L, 60L, null)));
    when(this.filterChain.filter(any())).thenReturn(Mono.empty());

    StepVerifier.create(this.filtro.filter(exchange, this.filterChain))
        .verifyComplete();

    assertThat(exchange.getResponse().getHeaders().getFirst("X-Rate-Limit-Remaining"))
        .isEqualTo("99");
  }

  @Test
  @DisplayName("Failing Path: Ruta general sobre 100 req/min retorna HTTP 429 con JSON uniforme")
  void filtroRechazaRutaGeneralConHttp429CuandoSuperaLimite() {
    MockServerHttpRequest request = MockServerHttpRequest.get("/api/donaciones")
        .header("X-Forwarded-For", "181.20.30.40")
        .build();
    MockServerWebExchange exchange = MockServerWebExchange.from(request);

    when(this.servicioRateLimit.verificarRutaGeneral("ip:181.20.30.40"))
        .thenReturn(Mono.just(
            new ResultadoRateLimit(false, 0L, 600L, "Superaste el límite de 100 solicitudes")));

    StepVerifier.create(this.filtro.filter(exchange, this.filterChain))
        .verifyComplete();

    assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
    assertThat(exchange.getResponse().getHeaders().getFirst("Retry-After")).isEqualTo("600");
    assertThat(exchange.getResponse().getHeaders().getFirst("X-Rate-Limit-Remaining"))
        .isEqualTo("0");

    String body = leerCuerpo(exchange);
    assertThat(body).contains("\"status\":429");
    assertThat(body).contains("\"path\":\"/api/donaciones\"");
    assertThat(body).contains("\"retryAfterSeconds\":600");
    verify(this.filterChain, never()).filter(any());
  }

  @Test
  @DisplayName("Failing Path: Ruta auth bloqueada en cooldown retorna HTTP 429 inmediatamente")
  void filtroRechazaRutaAuthEnCooldownConHttp429() {
    MockServerHttpRequest request = MockServerHttpRequest.post("/api/auth/login")
        .header("X-Forwarded-For", "181.20.30.40")
        .build();
    MockServerWebExchange exchange = MockServerWebExchange.from(request);

    when(this.servicioRateLimit.verificarBloqueoAuth("ip:181.20.30.40"))
        .thenReturn(Mono.just(
            new ResultadoRateLimit(false, 0L, 600L, "Debés esperar 10 minutos")));

    StepVerifier.create(this.filtro.filter(exchange, this.filterChain))
        .verifyComplete();

    assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
    assertThat(exchange.getResponse().getHeaders().getFirst("Retry-After")).isEqualTo("600");
    verify(this.filterChain, never()).filter(any());
  }

  @Test
  @DisplayName("Failing Path: Al alcanzar el 10mo fallo en auth transforma respuesta a HTTP 429")
  void filtroTransformaDecimoFalloDeAuthEnHttp429() {
    MockServerHttpRequest request = MockServerHttpRequest.post("/api/auth/login")
        .header("X-Forwarded-For", "181.20.30.40")
        .build();
    MockServerWebExchange exchange = MockServerWebExchange.from(request);

    when(this.servicioRateLimit.verificarBloqueoAuth("ip:181.20.30.40"))
        .thenReturn(Mono.just(new ResultadoRateLimit(true, 1L, 0L, null)));
    when(this.servicioRateLimit.registrarResultadoAuth("ip:181.20.30.40", false))
        .thenReturn(Mono.just(
            new ResultadoRateLimit(false, 0L, 60L, "Debés esperar 1 minuto")));

    when(this.filterChain.filter(any())).thenAnswer(invocation -> {
      ServerWebExchange mutated = invocation.getArgument(0);
      mutated.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
      DataBuffer buffer = mutated.getResponse().bufferFactory()
          .wrap("{\"detail\":\"Credenciales invalidas\"}".getBytes(StandardCharsets.UTF_8));
      return mutated.getResponse().writeWith(Mono.just(buffer));
    });

    StepVerifier.create(this.filtro.filter(exchange, this.filterChain))
        .verifyComplete();

    assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
    assertThat(exchange.getResponse().getHeaders().getFirst("Retry-After")).isEqualTo("60");
    assertThat(exchange.getResponse().getHeaders().getFirst("X-Rate-Limit-Remaining"))
        .isEqualTo("0");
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
