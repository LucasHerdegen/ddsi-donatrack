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
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtServiceImplem implements JwtService
{
  private static final String TOKEN_TYPE_CLAIM = "token_type";
  private static final String ACCESS_TYPE = "ACCESS";
  private static final String REFRESH_TYPE = "REFRESH";

  @Value("${security.jwt.secret}")
  private String secretKey;

  @Getter
  @Value("${security.jwt.expiration-seconds}")
  private Long jwtExpiration;

  @Getter
  @Value("${security.jwt.refresh-expiration-seconds:604800}")
  private Long jwtRefreshExpiration;

  @Override
  public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails)
  {
    Map<String, Object> claims = new HashMap<>();
    if (extraClaims != null)
    {
      claims.putAll(extraClaims);
    }
    claims.put(TOKEN_TYPE_CLAIM, ACCESS_TYPE);

    Date issuedAt = new Date();
    Date expiration = new Date(issuedAt.getTime() + this.jwtExpiration * 1000);

    return Jwts.builder()
        .claims(claims)
        .subject(userDetails.getUsername())
        .issuedAt(issuedAt)
        .expiration(expiration)
        .signWith(this.generateKey())
        .compact();
  }

  @Override
  public String generateRefreshToken(UserDetails userDetails)
  {
    Map<String, Object> claims = Map.of(TOKEN_TYPE_CLAIM, REFRESH_TYPE);

    Date issuedAt = new Date();
    Date expiration = new Date(issuedAt.getTime() + this.jwtRefreshExpiration * 1000);

    return Jwts.builder()
        .claims(claims)
        .subject(userDetails.getUsername())
        .issuedAt(issuedAt)
        .expiration(expiration)
        .signWith(this.generateKey())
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
    String username = this.extractUsername(token);
    String tokenType = this.extractClaim(token, claims -> claims.get(TOKEN_TYPE_CLAIM, String.class));
    boolean isNotRefresh = !REFRESH_TYPE.equals(tokenType);
    return userDetails.getUsername().equals(username) && !this.isTokenExpired(token) && isNotRefresh;
  }

  @Override
  public boolean isRefreshToken(String token)
  {
    String tokenType = this.extractClaim(token, claims -> claims.get(TOKEN_TYPE_CLAIM, String.class));
    return REFRESH_TYPE.equals(tokenType) && !this.isTokenExpired(token);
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
    Claims claims = this.extractAllClaims(token);
    return claimsResolver.apply(claims);
  }

  private boolean isTokenExpired(String token)
  {
    return this.extractClaim(token, Claims::getExpiration).before(new Date());
  }
}
