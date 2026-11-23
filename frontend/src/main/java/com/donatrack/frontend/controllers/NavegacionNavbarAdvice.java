package com.donatrack.frontend.controllers;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class NavegacionNavbarAdvice {

  @ModelAttribute("currentPath")
  public String currentPath(HttpServletRequest request) {
    if (request == null || request.getRequestURI() == null) {
      return "";
    }
    String uri = request.getRequestURI();
    String contextPath = request.getContextPath();
    if (contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath)) {
      return uri.substring(contextPath.length());
    }
    return uri;
  }
}
