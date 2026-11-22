package com.donatrack.apigateway.security;

import static org.assertj.core.api.Assertions.assertThat;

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
import org.springframework.http.HttpHeaders;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;

class ValidadorJwtGatewayTest {

  private static final String TEST_SECRET = Base64.getEncoder().encodeToString(
      "clave-secreta-de-prueba-para-validador-jwt-donatrack-gateway-64bytes!"
          .getBytes(StandardCharsets.UTF_8));
  private static final String OTRO_SECRET = Base64.getEncoder().encodeToString(
      "otra-clave-secreta-distinta-para-probar-firma-invalida-donatrack-64!!"
          .getBytes(StandardCharsets.UTF_8));

  private ValidadorJwtGateway validador;
  private SecretKey signingKey;
  private SecretKey otraKey;

  @BeforeEach
  void setUp() {
    PropiedadesJwtGateway propiedades = new PropiedadesJwtGateway();
    propiedades.setHabilitado(true);
    propiedades.setSecret(TEST_SECRET);
    this.validador = new ValidadorJwtGateway(propiedades);
    this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(TEST_SECRET));
    this.otraKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(OTRO_SECRET));
  }

  @Test
  @DisplayName("Happy Path: Token ACCESS valido extrae identificador, subject y rol")
  void validarTokenAccessValidoRetornaExito() {
    String token = Jwts.builder()
        .subject("admin")
        .claim("id", 1L)
        .claim("rol", "ADMIN")
        .claim("token_type", "ACCESS")
        .issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + 60_000L))
        .signWith(this.signingKey)
        .compact();

    ResultadoValidacionJwt resultado = this.validador.validarToken(token);

    assertThat(resultado.valido()).isTrue();
    assertThat(resultado.identificadorUsuario()).isEqualTo("1");
    assertThat(resultado.subject()).isEqualTo("admin");
    assertThat(resultado.rol()).isEqualTo("ADMIN");
    assertThat(resultado.motivoRechazo()).isNull();
  }

  @Test
  @DisplayName("Happy Path: Resultado de validacion se cachea en atributos del exchange")
  void validarExchangeCacheaResultadoEnAtributos() {
    String token = Jwts.builder()
        .subject("laura.gomez")
        .claim("id", 10L)
        .claim("token_type", "ACCESS")
        .issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + 60_000L))
        .signWith(this.signingKey)
        .compact();

    MockServerHttpRequest request = MockServerHttpRequest.get("/api/donaciones")
        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
        .build();
    MockServerWebExchange exchange = MockServerWebExchange.from(request);

    ResultadoValidacionJwt primero = this.validador.validarExchange(exchange);
    ResultadoValidacionJwt segundo = this.validador.validarExchange(exchange);

    assertThat(primero.valido()).isTrue();
    assertThat(segundo).isSameAs(primero);
  }

  @Test
  @DisplayName("Failing Path: Token expirado es rechazado con motivo claro")
  void validarTokenExpiradoRetornaInvalido() {
    String tokenExpirado = Jwts.builder()
        .subject("laura.gomez")
        .claim("id", 10L)
        .claim("token_type", "ACCESS")
        .issuedAt(new Date(System.currentTimeMillis() - 120_000L))
        .expiration(new Date(System.currentTimeMillis() - 60_000L))
        .signWith(this.signingKey)
        .compact();

    ResultadoValidacionJwt resultado = this.validador.validarToken(tokenExpirado);

    assertThat(resultado.valido()).isFalse();
    assertThat(resultado.motivoRechazo()).contains("expirado");
  }

  @Test
  @DisplayName("Failing Path: Token firmado con secreto distinto es rechazado")
  void validarTokenConFirmaInvalidaRetornaInvalido() {
    String tokenForjado = Jwts.builder()
        .subject("admin")
        .claim("id", 1L)
        .claim("rol", "ADMIN")
        .claim("token_type", "ACCESS")
        .issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + 60_000L))
        .signWith(this.otraKey)
        .compact();

    ResultadoValidacionJwt resultado = this.validador.validarToken(tokenForjado);

    assertThat(resultado.valido()).isFalse();
    assertThat(resultado.motivoRechazo()).contains("inválido");
  }

  @Test
  @DisplayName("Failing Path: Refresh token no puede usarse para acceder a recursos protegidos")
  void validarRefreshTokenRetornaInvalido() {
    String refreshToken = Jwts.builder()
        .subject("laura.gomez")
        .claim("token_type", "REFRESH")
        .issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + 60_000L))
        .signWith(this.signingKey)
        .compact();

    ResultadoValidacionJwt resultado = this.validador.validarToken(refreshToken);

    assertThat(resultado.valido()).isFalse();
    assertThat(resultado.motivoRechazo()).contains("refresh tokens");
  }

  @Test
  @DisplayName("Failing Path: Header Authorization ausente o malformado es rechazado")
  void validarHeaderInvalidoRetornaError() {
    assertThat(this.validador.validarHeaderAuthorization(null).valido()).isFalse();
    assertThat(this.validador.validarHeaderAuthorization("Basic abc").valido()).isFalse();
    assertThat(this.validador.validarHeaderAuthorization("Bearer   ").valido()).isFalse();
  }
}
