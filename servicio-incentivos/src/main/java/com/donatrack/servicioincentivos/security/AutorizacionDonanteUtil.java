package com.donatrack.servicioincentivos.security;

import com.donatrack.servicioincentivos.exceptions.AccesoDenegadoException;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Locale;

/**
 * Helper de autorización perimetral anti-IDOR para endpoints de donantes en incentivos.
 */
public final class AutorizacionDonanteUtil {

  private AutorizacionDonanteUtil() {
  }

  public static void validarAccesoDonante(HttpServletRequest request, Long donanteId) {
    validarPermiso(request, donanteId);
  }

  public static void validarModificacionDonante(HttpServletRequest request, Long donanteId) {
    validarPermiso(request, donanteId);
  }

  private static void validarPermiso(HttpServletRequest request, Long donanteId) {
    Claims claims = request != null ? (Claims) request.getAttribute("jwtClaims") : null;
    if (claims == null) {
      throw new AccesoDenegadoException("Acceso denegado: autenticación requerida");
    }

    String rol = normalizarRol(claims.get("rol", String.class));
    if ("ADMIN".equals(rol) || "ADMINISTRADOR".equals(rol)) {
      return;
    }

    Long usuarioId = extraerId(claims);
    if ("DONANTE".equals(rol)
        && donanteId != null
        && usuarioId != null
        && donanteId.equals(usuarioId)) {
      return;
    }

    throw new AccesoDenegadoException(
        "Acceso denegado: no tenés permisos sobre los datos de este donante");
  }

  private static String normalizarRol(String rolRaw) {
    if (rolRaw == null) {
      return "";
    }
    return rolRaw.trim().replaceFirst("^ROLE_", "").toUpperCase(Locale.ROOT);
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
}
