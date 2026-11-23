package com.donatrack.frontend.config;

import com.donatrack.frontend.controllers.AuthController;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RegistroPendienteInterceptor implements HandlerInterceptor {

  @Override
  public boolean preHandle(
      HttpServletRequest request,
      HttpServletResponse response,
      Object handler) throws Exception {
    HttpSession session = request.getSession(false);

    if (session != null && session.getAttribute(AuthController.ATRIBUTO_REGISTRO) != null) {
      String uri = request.getRequestURI();
      String contextPath = request.getContextPath();
      String path = (contextPath != null && !contextPath.isEmpty())
          ? uri.substring(contextPath.length())
          : uri;

      if (path.startsWith("/registro")
          || path.startsWith("/logout")
          || "/legal".equals(path)
          || "/privacidad".equals(path)
          || path.startsWith("/css/")
          || path.startsWith("/js/")
          || path.startsWith("/images/")
          || path.startsWith("/webjars/")
          || "/favicon.ico".equals(path)
          || "/favicon.svg".equals(path)) {
        return true;
      }

      response.sendRedirect(contextPath + "/registro/perfil");
      return false;
    }

    return true;
  }
}
