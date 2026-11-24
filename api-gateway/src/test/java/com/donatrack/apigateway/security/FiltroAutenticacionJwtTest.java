package com.donatrack.apigateway.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class FiltroAutenticacionJwtTest {

  private static final String TEST_SECRET = Base64.getEncoder().encodeToString(
      "clave-secreta-de-prueba-para-filtro-jwt-donatrack-gateway-64bytes!!!"
          .getBytes(StandardCharsets.UTF_8));

  @Mock
  private GatewayFilterChain filterChain;

  private FiltroAutenticacionJwt filtro;
  private SecretKey signingKey;

  @BeforeEach
  void setUp() {
    PropiedadesJwtGateway propiedades = new PropiedadesJwtGateway();
    propiedades.setHabilitado(true);
    propiedades.setSecret(TEST_SECRET);
    ValidadorJwtGateway validadorJwt = new ValidadorJwtGateway(propiedades);
    PoliticaRutasPublicas politica = new PoliticaRutasPublicas();
    ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    this.filtro = new FiltroAutenticacionJwt(propiedades, validadorJwt, politica, objectMapper);
    this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(TEST_SECRET));
  }

  @Test
  @DisplayName("Happy Path: Ruta protegida con JWT valido continua preservando Authorization")
  void rutaProtegidaConJwtValidoContinuaCadena() {
    String token = emitirTokenValido("admin", 1L, "ADMIN", "ACCESS");
    MockServerHttpRequest request = MockServerHttpRequest.post("/api/donaciones")
        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
        .build();
    MockServerWebExchange exchange = MockServerWebExchange.from(request);
    when(this.filterChain.filter(exchange)).thenReturn(Mono.empty());

    StepVerifier.create(this.filtro.filter(exchange, this.filterChain))
        .verifyComplete();

    verify(this.filterChain).filter(exchange);
    assertThat(exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION))
        .isEqualTo("Bearer " + token);
  }

  @ParameterizedTest
  @CsvSource({
      "POST, /api/auth/login",
      "POST, /api/auth/register",
      "POST, /api/auth/social-login",
      "POST, /api/auth/refresh",
      "GET, /api/entidades-beneficiarias",
      "GET, /api/entidades-beneficiarias/1/necesidades",
      "GET, /api/categorias",
      "GET, /api/categorias/1/subcategorias",
      "GET, /api/subcategorias",
      "GET, /api/entregas/11/fotos/0",
      "POST, /api/webhook/rutas/callback",
      "POST, /api/notificaciones/estados/email",
      "POST, /com.donatrack.logistica.grpc.CamionTrackingService/SeguirCamiones",
      "OPTIONS, /api/donaciones"
  })
  @DisplayName("Happy Path: Rutas publicas y webhooks pasan sin token JWT")
  void rutasPublicasPasanSinJwt(String metodo, String path) {
    MockServerHttpRequest request = MockServerHttpRequest
        .method(HttpMethod.valueOf(metodo), path)
        .build();
    MockServerWebExchange exchange = MockServerWebExchange.from(request);
    when(this.filterChain.filter(exchange)).thenReturn(Mono.empty());

    StepVerifier.create(this.filtro.filter(exchange, this.filterChain))
        .verifyComplete();

    verify(this.filterChain).filter(exchange);
  }

  @Test
  @DisplayName("Happy Path: GET /api/donaciones/segmentadas?estado=ENTREGADA pasa sin token JWT")
  void donacionesSegmentadasEntregadasPublicasPasanSinJwt() {
    MockServerHttpRequest request = MockServerHttpRequest
        .get("/api/donaciones/segmentadas?estado=ENTREGADA&page=1&size=200")
        .build();
    MockServerWebExchange exchange = MockServerWebExchange.from(request);
    when(this.filterChain.filter(exchange)).thenReturn(Mono.empty());

    StepVerifier.create(this.filtro.filter(exchange, this.filterChain))
        .verifyComplete();

    verify(this.filterChain).filter(exchange);
  }

  @ParameterizedTest
  @CsvSource({
      "GET, /api/donaciones/segmentadas",
      "GET, /api/donaciones/segmentadas?estado=EN_DEPOSITO",
      "GET, /api/donaciones/segmentadas?estado=ENTREGADA&donanteId=3",
      "GET, /api/donaciones/segmentadas?estado=ENTREGADA&estado=EN_DEPOSITO",
      "GET, /api/donaciones/segmentadas/22"
  })
  @DisplayName("Failing Path (H-01): Donaciones segmentadas internas o por ID sin JWT dan 401")
  void donacionesSegmentadasNoPublicasSinJwtRetornan401(String metodo, String uri) {
    MockServerHttpRequest request = MockServerHttpRequest
        .method(HttpMethod.valueOf(metodo), uri)
        .build();
    MockServerWebExchange exchange = MockServerWebExchange.from(request);

    StepVerifier.create(this.filtro.filter(exchange, this.filterChain))
        .verifyComplete();

    assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    verify(this.filterChain, never()).filter(any());
  }

  @ParameterizedTest
  @CsvSource({
      "POST, /api/donaciones",
      "GET, /api/donaciones/5",
      "GET, /api/donantes/me",
      "GET, /api/entidades-beneficiarias/usuario/17",
      "GET, /api/entidades-beneficiarias/17/donaciones",
      "POST, /api/entidades-beneficiarias/1/necesidades",
      "GET, /api/auth/me",
      "PUT, /api/auth/password",
      "GET, /api/camiones",
      "GET, /api/ranking",
      "GET, /api/notificaciones/1",
      "POST, /api/notificaciones/1/leer",
      "POST, /api/entregas/11/fotos",
      "GET, /api/entregas/11/fotos",
      "GET, /api/entregas/diarias/hoy"
  })
  @DisplayName("Failing Path: Rutas protegidas sin JWT retornan HTTP 401 fail-fast sin enrutar")
  void rutasProtegidasSinJwtRetornan401SinEnrutar(String metodo, String path) {
    MockServerHttpRequest request = MockServerHttpRequest
        .method(HttpMethod.valueOf(metodo), path)
        .build();
    MockServerWebExchange exchange = MockServerWebExchange.from(request);

    StepVerifier.create(this.filtro.filter(exchange, this.filterChain))
        .verifyComplete();

    assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    assertThat(exchange.getResponse().getHeaders().getFirst(HttpHeaders.WWW_AUTHENTICATE))
        .isEqualTo("Bearer");
    String body = leerCuerpo(exchange);
    assertThat(body).contains("\"status\":401");
    assertThat(body).contains("\"path\":\"" + path + "\"");
    verify(this.filterChain, never()).filter(any());
  }

  @Test
  @DisplayName("Failing Path: Token REFRESH o expirado en ruta protegida retorna HTTP 401")
  void tokenRefreshEnRutaProtegidaRetorna401() {
    String refreshToken = emitirTokenValido("laura.gomez", 10L, "DONANTE", "REFRESH");
    MockServerHttpRequest request = MockServerHttpRequest.get("/api/donantes/me")
        .header(HttpHeaders.AUTHORIZATION, "Bearer " + refreshToken)
        .build();
    MockServerWebExchange exchange = MockServerWebExchange.from(request);

    StepVerifier.create(this.filtro.filter(exchange, this.filterChain))
        .verifyComplete();

    assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    assertThat(leerCuerpo(exchange)).contains("refresh tokens");
    verify(this.filterChain, never()).filter(any());
  }

  private String emitirTokenValido(String subject, Long id, String rol, String tipo) {
    return Jwts.builder()
        .subject(subject)
        .claim("id", id)
        .claim("rol", rol)
        .claim("token_type", tipo)
        .issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + 60_000L))
        .signWith(this.signingKey)
        .compact();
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
