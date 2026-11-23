package com.donatrack.serviciologistica.security;

import io.jsonwebtoken.Claims;
import java.util.Locale;

public record UsuarioAutenticadoJwt(Long id, String rol) {

  public static UsuarioAutenticadoJwt desdeClaims(Claims claims) {
    if (claims == null) {
      return null;
    }
    Long id = extraerId(claims);
    String rolRaw = claims.get("rol", String.class);
    String rolNormalizado = rolRaw == null
        ? ""
        : rolRaw.trim().replaceFirst("^ROLE_", "").toUpperCase(Locale.ROOT);
    return new UsuarioAutenticadoJwt(id, rolNormalizado);
  }

  private static Long extraerId(Claims claims) {
    Object idObj = claims.get("id");
    if (idObj instanceof Number numero) {
      return numero.longValue();
    }
    if (idObj instanceof String texto) {
      Long parsed = parsearLong(texto);
      if (parsed != null) {
        return parsed;
      }
    }
    return parsearLong(claims.getSubject());
  }

  private static Long parsearLong(String valor) {
    if (valor == null || valor.isBlank()) {
      return null;
    }
    try {
      return Long.parseLong(valor.trim());
    } catch (NumberFormatException ex) {
      return null;
    }
  }

  public boolean esAdmin() {
    return "ADMIN".equals(rol) || "ADMINISTRADOR".equals(rol);
  }

  public boolean esChofer() {
    return "CHOFER".equals(rol);
  }

  public boolean esDonante() {
    return "DONANTE".equals(rol);
  }

  public boolean esEntidad() {
    return "ENTIDAD_BENEFICIARIA".equals(rol);
  }
}
