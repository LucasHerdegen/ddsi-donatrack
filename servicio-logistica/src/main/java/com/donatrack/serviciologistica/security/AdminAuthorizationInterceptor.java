package com.donatrack.serviciologistica.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Interceptor RBAC que valida {@link SoloAdmin} y {@link RolesPermitidos}
 * contra el claim {@code rol} presente en {@code jwtClaims}.
 * Ante ausencia de credenciales válidas o rol insuficiente responde HTTP 403 Forbidden.
 */
@Component
public class AdminAuthorizationInterceptor implements HandlerInterceptor {

  private static final Set<String> ROLES_ADMIN = Set.of("ADMIN", "ADMINISTRADOR");

  @Override
  public boolean preHandle(
      @NonNull HttpServletRequest request,
      @NonNull HttpServletResponse response,
      @NonNull Object handler) throws Exception {
    if (!(handler instanceof HandlerMethod handlerMethod)) {
      return true;
    }

    Set<String> rolesRequeridos = resolverRolesRequeridos(handlerMethod);
    if (rolesRequeridos.isEmpty()) {
      return true;
    }

    Claims claims = (Claims) request.getAttribute("jwtClaims");
    if (claims == null) {
      response.sendError(
          HttpServletResponse.SC_FORBIDDEN, "Acceso restringido: autenticación requerida");
      return false;
    }

    String rolNormalizado = normalizarRol(claims.get("rol", String.class));
    if (!rolesRequeridos.contains(rolNormalizado)) {
      response.sendError(
          HttpServletResponse.SC_FORBIDDEN,
          "Acceso denegado: no posee los permisos necesarios para esta operación");
      return false;
    }

    return true;
  }

  private Set<String> resolverRolesRequeridos(HandlerMethod handlerMethod) {
    RolesPermitidos rolesMetodo = handlerMethod.getMethodAnnotation(RolesPermitidos.class);
    if (rolesMetodo != null) {
      return expandirRoles(rolesMetodo.value());
    }
    if (handlerMethod.hasMethodAnnotation(SoloAdmin.class)) {
      return ROLES_ADMIN;
    }

    Class<?> beanType = handlerMethod.getBeanType();
    RolesPermitidos rolesClase = beanType.getAnnotation(RolesPermitidos.class);
    if (rolesClase != null) {
      return expandirRoles(rolesClase.value());
    }
    if (beanType.isAnnotationPresent(SoloAdmin.class)) {
      return ROLES_ADMIN;
    }

    return Set.of();
  }

  private Set<String> expandirRoles(String[] rolesDeclarados) {
    Set<String> roles = Arrays.stream(rolesDeclarados)
        .map(this::normalizarRol)
        .filter(r -> !r.isEmpty())
        .collect(Collectors.toSet());
    if (roles.contains("ADMIN") || roles.contains("ADMINISTRADOR")) {
      roles.add("ADMIN");
      roles.add("ADMINISTRADOR");
    }
    return roles;
  }

  private String normalizarRol(String rol) {
    if (rol == null) {
      return "";
    }
    return rol.trim().replaceFirst("^ROLE_", "").toUpperCase(Locale.ROOT);
  }
}
