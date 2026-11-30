package com.donatrack.apigateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

/**
 * Validador stateless de firma, expiración y tipo de token JWT en {@code api-gateway}.
 * Cachea el resultado de validación en los atributos del {@link ServerWebExchange} para evitar
 * verificar dos veces la misma firma entre Rate Limiting y el filtro perimetral JWT.
 */
@Component
public class ValidadorJwtGateway {

  public static final String ATTR_RESULTADO_JWT =
      ValidadorJwtGateway.class.getName() + ".resultadoJwt";

  private static final String PREFIJO_BEARER = "Bearer ";
  private static final String CLAIM_TOKEN_TYPE = "token_type";
  private static final String TIPO_REFRESH = "REFRESH";
  private static final String CLAIM_ID = "id";
  private static final String CLAIM_ROL = "rol";

  private final PropiedadesJwtGateway propiedades;

  public ValidadorJwtGateway(PropiedadesJwtGateway propiedades) {
    this.propiedades = propiedades;
  }

  public ResultadoValidacionJwt validarExchange(ServerWebExchange exchange) {
    Object cacheado = exchange.getAttribute(ATTR_RESULTADO_JWT);
    if (cacheado instanceof ResultadoValidacionJwt resultado) {
      return resultado;
    }

    String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
    ResultadoValidacionJwt resultado = validarHeaderAuthorization(authHeader);
    exchange.getAttributes().put(ATTR_RESULTADO_JWT, resultado);
    return resultado;
  }

  public ResultadoValidacionJwt validarHeaderAuthorization(String authHeader) {
    if (authHeader == null || !authHeader.startsWith(PREFIJO_BEARER)) {
      return ResultadoValidacionJwt.invalido(
          "Falta el encabezado Authorization con formato Bearer válido.");
    }
    String token = authHeader.substring(PREFIJO_BEARER.length()).trim();
    if (token.isEmpty()) {
      return ResultadoValidacionJwt.invalido("El token Bearer está vacío.");
    }
    return validarToken(token);
  }

  public ResultadoValidacionJwt validarToken(String token) {
    if (token == null || token.isBlank()) {
      return ResultadoValidacionJwt.invalido("El token JWT está vacío.");
    }
    String secret = this.propiedades.getSecret();
    if (secret == null || secret.isBlank()) {
      return ResultadoValidacionJwt.invalido(
          "Secreto JWT no configurado en el API Gateway.");
    }

    try {
      SecretKey signingKey = construirClaveFirma(secret);
      Claims claims = Jwts.parser()
          .verifyWith(signingKey)
          .build()
          .parseSignedClaims(token)
          .getPayload();

      String tokenType = claims.get(CLAIM_TOKEN_TYPE, String.class);
      if (TIPO_REFRESH.equalsIgnoreCase(tokenType)) {
        return ResultadoValidacionJwt.invalido(
            "Los refresh tokens no pueden utilizarse para acceder a recursos protegidos.");
      }

      String subject = claims.getSubject();
      String identificador = extraerIdentificador(claims, subject);
      if (identificador == null || identificador.isBlank()) {
        return ResultadoValidacionJwt.invalido(
            "El token JWT no contiene identificador de usuario válido.");
      }

      Object rolObj = claims.get(CLAIM_ROL);
      String rol = rolObj != null ? String.valueOf(rolObj) : null;
      return ResultadoValidacionJwt.valido(identificador, subject, rol);
    } catch (ExpiredJwtException e) {
      return ResultadoValidacionJwt.invalido("El token JWT ha expirado.");
    } catch (JwtException | IllegalArgumentException e) {
      return ResultadoValidacionJwt.invalido("El token JWT es inválido.");
    }
  }

  private SecretKey construirClaveFirma(String secretBase64) {
    byte[] keyBytes = Decoders.BASE64.decode(secretBase64);
    return Keys.hmacShaKeyFor(keyBytes);
  }

  private String extraerIdentificador(Claims claims, String subject) {
    Object idObj = claims.get(CLAIM_ID);
    if (idObj != null) {
      String idTexto = String.valueOf(idObj).trim();
      if (!idTexto.isEmpty()) {
        return idTexto;
      }
    }
    return subject != null ? subject.trim() : null;
  }
}
