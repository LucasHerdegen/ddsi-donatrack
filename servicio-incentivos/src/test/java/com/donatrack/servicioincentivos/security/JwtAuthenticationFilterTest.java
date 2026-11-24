package com.donatrack.servicioincentivos.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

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

  @Test
  @DisplayName("Petición con refresh token firmado retorna 401 Unauthorized")
  void requestConRefreshTokenRetorna401() throws Exception {
    String secreto =
        "oUmDLUfDCp9OiWe2YkbmiL6ISaL4O/ufhLT6E2lEHbI3im6nrMFaNLN6IL/GiB/JJP2lM2GdOTvA+yopUW/7Ew==";
    JwtUtils realJwtUtils = new JwtUtils();
    ReflectionTestUtils.setField(realJwtUtils, "jwtSecret", secreto);
    JwtAuthenticationFilter realFilter = new JwtAuthenticationFilter(
        realJwtUtils,
        new String[]{"/v3/api-docs", "/swagger-ui", "/actuator", "/api/health"});

    String refreshToken = Jwts.builder()
        .claim("token_type", "REFRESH")
        .subject("admin")
        .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(secreto)))
        .compact();

    MockHttpServletRequest refreshReq = new MockHttpServletRequest("GET", "/api/donantes/3/metricas");
    refreshReq.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + refreshToken);
    MockHttpServletResponse refreshResp = new MockHttpServletResponse();

    realFilter.doFilter(refreshReq, refreshResp, filterChain);

    assertEquals(HttpServletResponse.SC_UNAUTHORIZED, refreshResp.getStatus());
    verify(filterChain, never()).doFilter(refreshReq, refreshResp);
  }
}
