package com.donatrack.servicionotificaciones.dto.Security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;

import javax.crypto.SecretKey;

public class JwtUtils {
    @Value("${jwt.secret:oUmDLUfDCp9OiWe2YkbmiL6ISaL4O/ufhLT6E2lEHbI3im6nrMFaNLN6IL/GiB/JJP2lM2GdOTvA+yopUW/7Ew==}")
    private String jwtSecret;

    private SecretKey getSigningKey()
    {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public Claims validateAndGetClaims(String token) throws JwtException
    {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
