package com.donatrack.frontend.config;

import com.donatrack.frontend.dto.api.auth.ClaimsDeToken;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class LectorDeToken {

  private static final int PARTES_DE_UN_JWT = 3;
  private static final int PAYLOAD = 1;

  private final ObjectReader reader;

  public LectorDeToken(ObjectMapper objectMapper) {
    this.reader = objectMapper.readerFor(ClaimsDeToken.class);
  }

  public ClaimsDeToken leer(String token) {
    ClaimsDeToken claims = deserializar(payloadDe(token));

    if (claims.id() == null || claims.rol() == null) {
      throw new BackendNoDisponibleException(
          "El token de servicio-autenticacion no trae id y rol");
    }

    return claims;
  }

  private String payloadDe(String token) {
    if (token == null) {
      throw new BackendNoDisponibleException("servicio-autenticacion no devolvio un token");
    }

    String[] partes = token.split("\\.");

    if (partes.length != PARTES_DE_UN_JWT) {
      throw new BackendNoDisponibleException(
          "servicio-autenticacion devolvio un token con formato desconocido");
    }

    try {
      return new String(Base64.getUrlDecoder().decode(partes[PAYLOAD]), StandardCharsets.UTF_8);
    } catch (IllegalArgumentException e) {
      throw new BackendNoDisponibleException("No se pudo leer el token de servicio-autenticacion");
    }
  }

  private ClaimsDeToken deserializar(String payload) {
    try {
      return this.reader.readValue(payload);
    } catch (JsonProcessingException e) {
      throw new BackendNoDisponibleException("No se pudo leer el token de servicio-autenticacion");
    }
  }
}
