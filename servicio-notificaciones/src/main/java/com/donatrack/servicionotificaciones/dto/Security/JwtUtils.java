package com.donatrack.servicionotificaciones.dto.Security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;

public class JwtUtils {

  private static final String DEFAULT_DEV_SECRET =
      "oUmDLUfDCp9OiWe2YkbmiL6ISaL4O/ufhLT6E2lEHbI3im6nrMFaNLN6IL/GiB/JJP2lM2GdOTvA+yopUW/7Ew==";

  @Value("${jwt.secret:" + DEFAULT_DEV_SECRET + "}")
  private String jwtSecret;

  private SecretKey getSigningKey() {
    byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
    return Keys.hmacShaKeyFor(keyBytes);
  }

  public Claims validateAndGetClaims(String token) throws JwtException {
    Claims claims = Jwts.parser()
        .verifyWith(getSigningKey())
        .build()
        .parseSignedClaims(token)
        .getPayload();
    String tokenType = claims.get("token_type", String.class);
    if ("REFRESH".equalsIgnoreCase(tokenType)) {
      throw new UnsupportedJwtException(
          "Los refresh tokens no pueden utilizarse para acceder a recursos protegidos.");
    }
    return claims;
  }
}
