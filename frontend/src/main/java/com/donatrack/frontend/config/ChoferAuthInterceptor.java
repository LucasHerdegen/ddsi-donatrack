package com.donatrack.frontend.config;

import com.donatrack.frontend.controllers.AuthController;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class ChoferAuthInterceptor implements HandlerInterceptor {

  @Override
  public boolean preHandle(
      HttpServletRequest request,
      HttpServletResponse response,
      Object handler) throws Exception {
    HttpSession session = request.getSession(false);
    if (!SeguridadUtil.estaAutenticado(session)) {
      SeguridadUtil.marcarAdvertenciaLogin(
          request.getSession(true), AuthController.MENSAJE_REQUIERE_LOGIN);
      response.sendRedirect(request.getContextPath() + "/login");
      return false;
    }
    if (!SeguridadUtil.esChofer(session) && !SeguridadUtil.esAdmin(session)) {
      response.sendRedirect(request.getContextPath() + "/forbidden");
      return false;
    }
    return true;
  }
}
