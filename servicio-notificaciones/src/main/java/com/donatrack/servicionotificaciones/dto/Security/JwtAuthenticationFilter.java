package com.donatrack.servicionotificaciones.dto.Security;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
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

  private static final String DEFAULT_EXCLUDED =
      "/v3/api-docs,/swagger-ui,/actuator,/api/health,/api/notificaciones/estados";

  private final JwtUtils jwtUtils;
  private final List<String> excludedPaths;

  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "JwtUtils es un bean singleton stateless administrado por Spring.")
  public JwtAuthenticationFilter(
      JwtUtils jwtUtils,
      @Value("${jwt.excluded-paths:" + DEFAULT_EXCLUDED + "}")
          String[] excludedPathsArray) {
    this.jwtUtils = jwtUtils;
    this.excludedPaths = List.copyOf(Arrays.asList(excludedPathsArray));
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    String path = request.getRequestURI();
    return excludedPaths.stream().anyMatch(path::startsWith);
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request,
      @NonNull HttpServletResponse response,
      @NonNull FilterChain filterChain)
      throws ServletException, IOException {
    String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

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
