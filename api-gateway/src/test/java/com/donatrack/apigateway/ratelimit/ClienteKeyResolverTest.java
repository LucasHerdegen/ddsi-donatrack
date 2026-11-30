package com.donatrack.apigateway.ratelimit;

import static org.assertj.core.api.Assertions.assertThat;

import com.donatrack.apigateway.security.PropiedadesJwtGateway;
import com.donatrack.apigateway.security.ValidadorJwtGateway;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;

class ClienteKeyResolverTest {

  private static final String TEST_SECRET = Base64.getEncoder().encodeToString(
      "clave-secreta-de-prueba-para-tests-unitarios-donatrack-gateway-64bytes!!"
          .getBytes(StandardCharsets.UTF_8));

  private ClienteKeyResolver resolver;
  private SecretKey signingKey;

  @BeforeEach
  void setUp() {
    PropiedadesJwtGateway propiedades = new PropiedadesJwtGateway();
    propiedades.setHabilitado(true);
    propiedades.setSecret(TEST_SECRET);
    ValidadorJwtGateway validadorJwt = new ValidadorJwtGateway(propiedades);
    this.resolver = new ClienteKeyResolver(validadorJwt);
    this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(TEST_SECRET));
  }

  @Test
  @DisplayName("Happy Path: Ruta general con JWT valido resuelve clave por id de usuario")
  void resolverClaveGeneralConJwtValidoRetornaPrefijoUsuarioConId() {
    String jwt = Jwts.builder()
        .subject("laura.gomez")
        .claim("id", 42L)
        .claim("rol", "DONANTE")
        .claim("token_type", "ACCESS")
        .issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + 60_000L))
        .signWith(this.signingKey)
        .compact();

    MockServerHttpRequest request = MockServerHttpRequest.get("/api/donaciones")
        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
        .header("X-Forwarded-For", "190.10.20.30")
        .build();
    MockServerWebExchange exchange = MockServerWebExchange.from(request);

    String clave = this.resolver.resolverClaveGeneral(exchange);

    assertThat(clave).isEqualTo("usr:42");
  }

  @Test
  @DisplayName("Happy Path: JWT valido sin claim id utiliza el subject como identificador")
  void resolverClaveGeneralConJwtValidoSinClaimIdUsaSubject() {
    String jwt = Jwts.builder()
        .subject("martin.rodriguez")
        .claim("token_type", "ACCESS")
        .issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + 60_000L))
        .signWith(this.signingKey)
        .compact();

    MockServerHttpRequest request = MockServerHttpRequest.get("/api/donaciones")
        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
        .header("X-Forwarded-For", "190.10.20.30")
        .build();
    MockServerWebExchange exchange = MockServerWebExchange.from(request);

    String clave = this.resolver.resolverClaveGeneral(exchange);

    assertThat(clave).isEqualTo("usr:martin.rodriguez");
  }

  @Test
  @DisplayName("Failing Path: Token Bearer invalido hace fallback a IP para evitar evasion")
  void resolverClaveGeneralConTokenInvalidoUsaFallbackIp() {
    MockServerHttpRequest request = MockServerHttpRequest.get("/api/donaciones")
        .header(HttpHeaders.AUTHORIZATION, "Bearer token-falso-rotativo-123")
        .header("X-Forwarded-For", "190.10.20.30")
        .build();
    MockServerWebExchange exchange = MockServerWebExchange.from(request);

    String clave = this.resolver.resolverClaveGeneral(exchange);

    assertThat(clave).isEqualTo("ip:190.10.20.30");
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
  @DisplayName("Failing Path: Sin token, X-Forwarded-For ni remoteAddress retorna desconocido")
  void resolverClaveSinDatosRetornaDesconocido() {
    MockServerHttpRequest request = MockServerHttpRequest.get("/api/donaciones").build();
    MockServerWebExchange exchange = MockServerWebExchange.from(request);

    String clave = this.resolver.resolverClaveGeneral(exchange);

    assertThat(clave).isEqualTo("ip:desconocido");
  }
}
