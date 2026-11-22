package com.donatrack.servicioincentivos.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class JwtAuthenticationFilterTest {

  private JwtUtils jwtUtils;
  private JwtAuthenticationFilter filter;
  private FilterChain filterChain;
  private MockHttpServletRequest request;
  private MockHttpServletResponse response;

  @BeforeEach
  void setUp() {
    jwtUtils = mock(JwtUtils.class);
    filter = new JwtAuthenticationFilter(
        jwtUtils, new String[]{"/v3/api-docs", "/swagger-ui", "/actuator", "/api/health"});
    filterChain = mock(FilterChain.class);
    request = new MockHttpServletRequest();
    response = new MockHttpServletResponse();
  }

  @Test
  @DisplayName("Petición sin header Authorization retorna 401 Unauthorized y no continúa")
  void requestSinAuthHeaderRetorna401() throws Exception {
    request.setRequestURI("/api/ranking/2026/11");
    request.setMethod("GET");

    filter.doFilter(request, response, filterChain);

    assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
    verify(filterChain, never()).doFilter(request, response);
  }

  @Test
  @DisplayName("Petición con header Authorization no Bearer retorna 401 Unauthorized")
  void requestConHeaderNoBearerRetorna401() throws Exception {
    request.setRequestURI("/api/donantes/1/metricas");
    request.setMethod("GET");
    request.addHeader(HttpHeaders.AUTHORIZATION, "Basic dXNlcjpwYXNz");

    filter.doFilter(request, response, filterChain);

    assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
    verify(filterChain, never()).doFilter(request, response);
  }

  @Test
  @DisplayName("Petición con token expirado o inválido retorna 401 Unauthorized")
  void requestConTokenExpiradoRetorna401() throws Exception {
    request.setRequestURI("/api/donantes/1/mision");
    request.setMethod("GET");
    request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer token_expirado");

    when(jwtUtils.validateAndGetClaims("token_expirado"))
        .thenThrow(new JwtException("Token expired"));

    filter.doFilter(request, response, filterChain);

    assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
    verify(filterChain, never()).doFilter(request, response);
  }

  @Test
  @DisplayName("Petición con token válido continúa y setea atributos de claims")
  void requestConTokenValidoContinua() throws Exception {
    request.setRequestURI("/api/donantes/3/insignias");
    request.setMethod("GET");
    request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer token_valido");

    Claims claims = mock(Claims.class);
    when(claims.getSubject()).thenReturn("3");
    when(jwtUtils.validateAndGetClaims("token_valido")).thenReturn(claims);

    filter.doFilter(request, response, filterChain);

    assertEquals(HttpServletResponse.SC_OK, response.getStatus());
    verify(filterChain).doFilter(request, response);
    assertEquals(claims, request.getAttribute("jwtClaims"));
    assertEquals("3", request.getAttribute("jwtUserId"));
  }

  @Test
  @DisplayName("Endpoint excluido /api/health pasa sin requerir JWT")
  void endpointHealthPasaSinJwt() throws Exception {
    request.setRequestURI("/api/health");
    request.setMethod("GET");

    filter.doFilter(request, response, filterChain);

    assertEquals(HttpServletResponse.SC_OK, response.getStatus());
    verify(filterChain).doFilter(request, response);
  }
}
