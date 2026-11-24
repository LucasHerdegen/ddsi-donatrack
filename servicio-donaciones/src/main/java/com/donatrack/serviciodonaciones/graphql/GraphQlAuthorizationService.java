package com.donatrack.serviciodonaciones.graphql;

import com.donatrack.serviciodonaciones.exceptions.UnauthorizedAccessException;
import com.donatrack.serviciodonaciones.security.JwtUserDto;
import graphql.GraphQLContext;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Locale;
import java.util.Objects;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Servicio centralizado de autorización basada en claims JWT para resolvers GraphQL.
 */
@Component
public class GraphQlAuthorizationService {

  public static final String CLAVE_USUARIO_CONTEXTO = "jwtUser";

  public JwtUserDto extraerUsuarioDeClaims(Claims claims) {
    if (claims == null) {
      return null;
    }
    Long id = parsearLong(claims.get("id"));
    return JwtUserDto.builder()
        .id(id)
        .username(claims.get("username", String.class))
        .email(claims.get("email", String.class))
        .rol(claims.get("rol", String.class))
        .build();
  }

  public JwtUserDto obtenerUsuario(GraphQLContext context) {
    if (context != null && context.hasKey(CLAVE_USUARIO_CONTEXTO)) {
      Object valor = context.get(CLAVE_USUARIO_CONTEXTO);
      if (valor instanceof JwtUserDto dto) {
        return dto;
      }
    }
    RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
    if (attrs instanceof ServletRequestAttributes servletAttrs) {
      HttpServletRequest request = servletAttrs.getRequest();
      Object rawClaims = request.getAttribute("jwtClaims");
      if (rawClaims instanceof Claims claims) {
        return extraerUsuarioDeClaims(claims);
      }
    }
    return null;
  }

  public void requerirAdmin(GraphQLContext context) {
    JwtUserDto user = obtenerUsuario(context);
    if (!esAdmin(normalizarRol(user))) {
      throw new UnauthorizedAccessException(
          "Solo un administrador puede consultar este recurso");
    }
  }

  public void requerirPermisoDonante(GraphQLContext context, Long propietarioId) {
    JwtUserDto user = obtenerUsuario(context);
    if (user == null) {
      throw new UnauthorizedAccessException(
          "Autenticación requerida para consultar los datos del donante");
    }
    if (esAdmin(normalizarRol(user))) {
      return;
    }
    if (propietarioId == null
        || user.getId() == null
        || !Objects.equals(user.getId(), propietarioId)) {
      throw new UnauthorizedAccessException(
          "No tenés permisos para consultar los datos de otro donante");
    }
  }

  private String normalizarRol(JwtUserDto user) {
    if (user == null || user.getRol() == null) {
      return "";
    }
    return user.getRol().trim().replaceFirst("^ROLE_", "").toUpperCase(Locale.ROOT);
  }

  private boolean esAdmin(String rolNormalizado) {
    return "ADMIN".equals(rolNormalizado) || "ADMINISTRADOR".equals(rolNormalizado);
  }

  private Long parsearLong(Object valor) {
    if (valor instanceof Number number) {
      return number.longValue();
    }
    if (valor instanceof String texto && !texto.isBlank()) {
      try {
        return Long.parseLong(texto.trim());
      } catch (NumberFormatException ignored) {
        return null;
      }
    }
    return null;
  }
}
