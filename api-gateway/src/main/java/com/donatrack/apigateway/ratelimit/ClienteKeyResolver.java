package com.donatrack.apigateway.ratelimit;

import com.donatrack.apigateway.security.ResultadoValidacionJwt;
import com.donatrack.apigateway.security.ValidadorJwtGateway;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

/**
 * Resuelve la clave de Rate Limiting por usuario verificado ({@code usr:<id/sub>}) cuando la
 * petición trae un JWT con firma válida, y por IP cliente ({@code ip:<ip>}) para tráfico anónimo,
 * rutas de autenticación o tokens inválidos/forjados.
 */
@Component
public class ClienteKeyResolver {

  private static final String PREFIJO_BEARER = "Bearer ";
  private static final String HEADER_FORWARDED = "X-Forwarded-For";

  private final ValidadorJwtGateway validadorJwt;

  public ClienteKeyResolver(ValidadorJwtGateway validadorJwt) {
    this.validadorJwt = validadorJwt;
  }

  public String resolverClaveGeneral(ServerWebExchange exchange) {
    String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
    if (authHeader != null && authHeader.startsWith(PREFIJO_BEARER)) {
      ResultadoValidacionJwt resultado = this.validadorJwt.validarExchange(exchange);
      if (resultado.valido()
          && resultado.identificadorUsuario() != null
          && !resultado.identificadorUsuario().isBlank()) {
        return "usr:" + resultado.identificadorUsuario();
      }
    }
    return resolverClaveAuth(exchange);
  }

  public String resolverClaveAuth(ServerWebExchange exchange) {
    return "ip:" + extraerIp(exchange);
  }

  private String extraerIp(ServerWebExchange exchange) {
    String forwarded = exchange.getRequest().getHeaders().getFirst(HEADER_FORWARDED);
    if (forwarded != null && !forwarded.isBlank()) {
      String primeraIp = forwarded.split(",")[0].trim();
      if (!primeraIp.isEmpty()) {
        return primeraIp;
      }
    }

    InetSocketAddress remoteAddress = exchange.getRequest().getRemoteAddress();
    if (remoteAddress != null) {
      InetAddress address = remoteAddress.getAddress();
      if (address != null) {
        return address.getHostAddress();
      }
    }

    return "desconocido";
  }
}
