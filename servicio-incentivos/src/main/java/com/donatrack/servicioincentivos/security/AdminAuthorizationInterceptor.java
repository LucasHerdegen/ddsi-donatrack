package com.donatrack.servicioincentivos.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Interceptor que verifica que las peticiones a controladores o métodos anotados con
 * {@link SoloAdmin} posean un token JWT válido con rol ADMIN o ADMINISTRADOR.
 * En caso contrario, responde con HTTP 403 Forbidden.
 */
@Component
public class AdminAuthorizationInterceptor implements HandlerInterceptor {

  @Override
  public boolean preHandle(
      @NonNull HttpServletRequest request,
      @NonNull HttpServletResponse response,
      @NonNull Object handler) throws Exception {
    if (!(handler instanceof HandlerMethod handlerMethod)) {
      return true;
    }

    boolean requiereAdmin = handlerMethod.hasMethodAnnotation(SoloAdmin.class)
        || handlerMethod.getBeanType().isAnnotationPresent(SoloAdmin.class);

    if (!requiereAdmin) {
      return true;
    }

    Claims claims = (Claims) request.getAttribute("jwtClaims");
    if (claims == null) {
      response.sendError(
          HttpServletResponse.SC_FORBIDDEN, "Acceso restringido: autenticación requerida");
      return false;
    }

    String rol = claims.get("rol", String.class);
    String rolNormalizado = rol == null ? "" : rol.replaceFirst("^ROLE_", "");
    if (!"ADMIN".equalsIgnoreCase(rolNormalizado)
        && !"ADMINISTRADOR".equalsIgnoreCase(rolNormalizado)) {
      response.sendError(
          HttpServletResponse.SC_FORBIDDEN,
          "Acceso denegado: se requiere rol de administrador");
      return false;
    }

    return true;
  }
}
