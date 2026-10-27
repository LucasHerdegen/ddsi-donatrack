package com.donatrack.apigateway.ratelimit;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

@Component
public class ClienteKeyResolver {

  private static final String PREFIJO_BEARER = "Bearer ";
  private static final String HEADER_FORWARDED = "X-Forwarded-For";

  public String resolverClaveGeneral(ServerWebExchange exchange) {
    String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
    if (authHeader != null && authHeader.startsWith(PREFIJO_BEARER)) {
      String token = authHeader.substring(PREFIJO_BEARER.length()).trim();
      if (!token.isEmpty()) {
        return "usr:" + resumirToken(token);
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

  private String resumirToken(String token) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(hash, 0, 16);
    } catch (NoSuchAlgorithmException e) {
      return Integer.toHexString(token.hashCode());
    }
  }
}
