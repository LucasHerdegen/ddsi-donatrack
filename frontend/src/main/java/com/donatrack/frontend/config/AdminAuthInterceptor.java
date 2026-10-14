package com.donatrack.frontend.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
    if (!SeguridadUtil.esAdmin(request.getSession(false))) {
      response.sendRedirect(request.getContextPath() + "/forbidden");
      return false;
    }
    return true;
  }
}
