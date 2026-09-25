package com.donatrack.servicioautenticacion.services.implem;

import com.donatrack.servicioautenticacion.services.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtServiceImplem implements JwtService
{
  @Value("${security.jwt.secret}")
  private String secretKey;

  @Getter
  @Value("${security.jwt.expiration-seconds}")
  private Long jwtExpiration;

  @Override
  public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails)
  {
    Date issuedAt = new Date();
    Date expiration = new Date(issuedAt.getTime() + this.jwtExpiration * 1000);

    return Jwts.builder()
        .claims(extraClaims == null ? Map.of() : extraClaims)
        .subject(userDetails.getUsername())
        .issuedAt(issuedAt)
        .expiration(expiration)
        .signWith(generateKey())
        .compact();
  }

  @Override
  public String extractUsername(String token)
  {
    return this.extractClaim(token, Claims::getSubject);
  }

  @Override
  public boolean isTokenValid(String token, UserDetails userDetails)
  {
    return userDetails.getUsername().equals(this.extractUsername(token)) && !this.isTokenExpired(token);
  }

  private SecretKey generateKey()
  {
    byte[] bytes = Decoders.BASE64.decode(this.secretKey);
    return Keys.hmacShaKeyFor(bytes);
  }

  private Claims extractAllClaims(String token)
  {
    return Jwts.parser()
        .verifyWith(this.generateKey())
        .build()
        .parseSignedClaims(token)
        .getPayload();
  }

  private <T> T extractClaim(String token, Function<Claims, T> claimsResolver)
  {
    var claims = this.extractAllClaims(token);
    return claimsResolver.apply(claims);
  }

  private boolean isTokenExpired(String token)
  {
    return this.extractClaim(token, Claims::getExpiration).before(new Date());
  }
}
