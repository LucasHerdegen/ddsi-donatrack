package com.donatrack.frontend.controllers;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class NavegacionNavbarAdvice {

  private final String gatewayPublicUrl;

  public NavegacionNavbarAdvice(
      @Value("${api.public-gateway-url:}") String gatewayPublicUrl) {
    this.gatewayPublicUrl = normalizarGatewayUrl(gatewayPublicUrl);
  }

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

  @ModelAttribute("gatewayPublicUrl")
  public String gatewayPublicUrl() {
    return this.gatewayPublicUrl;
  }

  private static String normalizarGatewayUrl(String rawUrl) {
    if (rawUrl == null) {
      return "";
    }
    String limpia = rawUrl.trim();
    while (limpia.endsWith("/")) {
      limpia = limpia.substring(0, limpia.length() - 1);
    }
    return limpia;
  }
}
