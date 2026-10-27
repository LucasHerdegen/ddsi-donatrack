package com.donatrack.apigateway.ratelimit;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetSocketAddress;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;

class ClienteKeyResolverTest {

  private ClienteKeyResolver resolver;

  @BeforeEach
  void setUp() {
    this.resolver = new ClienteKeyResolver();
  }

  @Test
  @DisplayName("Happy Path: Ruta general con Bearer token resuelve clave hibrida por usuario")
  void resolverClaveGeneralConTokenRetornaPrefijoUsuario() {
    MockServerHttpRequest request = MockServerHttpRequest.get("/api/donaciones")
        .header(HttpHeaders.AUTHORIZATION, "Bearer token-jwt-valido-123")
        .header("X-Forwarded-For", "190.10.20.30")
        .build();
    MockServerWebExchange exchange = MockServerWebExchange.from(request);

    String clave = this.resolver.resolverClaveGeneral(exchange);

    assertThat(clave).startsWith("usr:");
    assertThat(clave).doesNotContain("token-jwt-valido-123");
  }

  @Test
  @DisplayName("Happy Path: Ruta general sin token usa X-Forwarded-For")
  void resolverClaveGeneralSinTokenUsaHeaderForwardedFor() {
    MockServerHttpRequest request = MockServerHttpRequest.get("/api/donaciones")
        .header("X-Forwarded-For", "200.55.12.9, 10.0.0.1")
        .build();
    MockServerWebExchange exchange = MockServerWebExchange.from(request);

    String clave = this.resolver.resolverClaveGeneral(exchange);

    assertThat(clave).isEqualTo("ip:200.55.12.9");
  }

  @Test
  @DisplayName("Happy Path: Ruta de auth extrae IP de remoteAddress cuando no hay X-Forwarded-For")
  void resolverClaveAuthUsaRemoteAddressCuandoNoHayHeader() {
    MockServerHttpRequest request = MockServerHttpRequest.post("/api/auth/login")
        .remoteAddress(new InetSocketAddress("192.168.1.50", 54321))
        .build();
    MockServerWebExchange exchange = MockServerWebExchange.from(request);

    String clave = this.resolver.resolverClaveAuth(exchange);

    assertThat(clave).isEqualTo("ip:192.168.1.50");
  }

  @Test
  @DisplayName("Failing Path: Sin token, sin X-Forwarded-For y sin remoteAddress retorna desconocido")
  void resolverClaveSinDatosRetornaDesconocido() {
    MockServerHttpRequest request = MockServerHttpRequest.get("/api/donaciones").build();
    MockServerWebExchange exchange = MockServerWebExchange.from(request);

    String clave = this.resolver.resolverClaveGeneral(exchange);

    assertThat(clave).isEqualTo("ip:desconocido");
  }
}
