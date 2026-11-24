package com.donatrack.serviciodonaciones.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.web.filter.OncePerRequestFilter;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

  private final JwtUtils jwtUtils;
  private final List<String> excludedPaths;

  public JwtAuthenticationFilter(
      JwtUtils jwtUtils,
      @Value("${jwt.excluded-paths:/v3/api-docs,/swagger-ui,/actuator,/graphiql}")
      String[] excludedPathsArray) {
    this.jwtUtils = jwtUtils;
    this.excludedPaths = Arrays.asList(excludedPathsArray);
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    String path = request.getRequestURI();
    if (excludedPaths.stream().anyMatch(path::startsWith)) {
      return true;
    }

    if ("GET".equalsIgnoreCase(request.getMethod())) {
      return esRutaPublicaEntidades(path);
    }

    return false;
  }

  private boolean esRutaPublicaEntidades(String path) {
    String normalizado = normalizarSinBarraFinal(path);
    return normalizado.startsWith("/api/entidades-beneficiarias")
        && !normalizado.startsWith("/api/entidades-beneficiarias/usuario")
        && !normalizado.endsWith("/donaciones");
  }

  private boolean esLecturaPublicaSegmentadas(HttpServletRequest request) {
    if (!"GET".equalsIgnoreCase(request.getMethod())) {
      return false;
    }
    String normalizado = normalizarSinBarraFinal(request.getRequestURI());
    if (!"/api/donaciones/segmentadas".equals(normalizado)) {
      return false;
    }
    String[] estados = request.getParameterValues("estado");
    if (estados == null || estados.length != 1 || estados[0] == null) {
      return false;
    }
    if (!"ENTREGADA".equalsIgnoreCase(estados[0].trim())) {
      return false;
    }
    String[] donantes = request.getParameterValues("donanteId");
    if (donantes != null) {
      for (String donante : donantes) {
        if (donante != null && !donante.isBlank()) {
          return false;
        }
      }
    }
    return true;
  }

  private String normalizarSinBarraFinal(String path) {
    return path.endsWith("/") && path.length() > 1
        ? path.substring(0, path.length() - 1)
        : path;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request,
      @NonNull HttpServletResponse response,
      @NonNull FilterChain filterChain)
      throws ServletException, IOException {

    String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

    if (authHeader == null && esLecturaPublicaSegmentadas(request)) {
      filterChain.doFilter(request, response);
      return;
    }

    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
      response.sendError(
          HttpServletResponse.SC_UNAUTHORIZED, "Missing or invalid Authorization header");
      return;
    }

    String token = authHeader.substring(7).trim();
    if (token.isEmpty()) {
      response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Empty Bearer token");
      return;
    }
    try {
      Claims claims = jwtUtils.validateAndGetClaims(token);
      request.setAttribute("jwtClaims", claims);
      request.setAttribute("jwtUserId", claims.getSubject());
      filterChain.doFilter(request, response);
    } catch (JwtException e) {
      response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired JWT token");
    }
  }
}
