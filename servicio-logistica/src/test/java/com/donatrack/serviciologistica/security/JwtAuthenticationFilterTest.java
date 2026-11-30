package com.donatrack.serviciologistica.security;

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
        jwtUtils,
        new String[]{
            "/v3/api-docs", "/swagger-ui", "/actuator", "/api/health", "/api/hello",
            "/api/webhook/rutas"
        });
    filterChain = mock(FilterChain.class);
    request = new MockHttpServletRequest();
    response = new MockHttpServletResponse();
  }

  @Test
  @DisplayName("Petición sin header Authorization a /api/camiones retorna 401 Unauthorized")
  void requestSinAuthHeaderRetorna401() throws Exception {
    request.setRequestURI("/api/camiones");
    request.setMethod("POST");

    filter.doFilter(request, response, filterChain);

    assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
    verify(filterChain, never()).doFilter(request, response);
  }

  @Test
  @DisplayName("Petición con token inválido o expirado retorna 401 Unauthorized")
  void requestConTokenInvalidoRetorna401() throws Exception {
    request.setRequestURI("/api/telemetria/seguimiento/11");
    request.setMethod("GET");
    request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer token_invalido");

    when(jwtUtils.validateAndGetClaims("token_invalido"))
        .thenThrow(new JwtException("Invalid token"));

    filter.doFilter(request, response, filterChain);

    assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
    verify(filterChain, never()).doFilter(request, response);
  }

  @Test
  @DisplayName("Petición con token válido continúa y setea jwtClaims y jwtUserId")
  void requestConTokenValidoContinua() throws Exception {
    request.setRequestURI("/api/telemetria/seguimiento/11");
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
  @DisplayName("GET /api/entregas/diarias/hoy (usado por script-camiones) pasa sin JWT")
  void rutasDiariasHoyPasaSinJwt() throws Exception {
    request.setRequestURI("/api/entregas/diarias/hoy");
    request.setMethod("GET");

    filter.doFilter(request, response, filterChain);

    assertEquals(HttpServletResponse.SC_OK, response.getStatus());
    verify(filterChain).doFilter(request, response);
  }

  @Test
  @DisplayName("GET /api/entregas/{id}/fotos/{index} pasa sin JWT y POST exige JWT")
  void fotoEntregaGetPublicoYPostProtegido() throws Exception {
    request.setRequestURI("/api/entregas/11/fotos/0");
    request.setMethod("GET");

    filter.doFilter(request, response, filterChain);

    assertEquals(HttpServletResponse.SC_OK, response.getStatus());
    verify(filterChain).doFilter(request, response);

    MockHttpServletRequest postReq = new MockHttpServletRequest();
    postReq.setRequestURI("/api/entregas/11/fotos");
    postReq.setMethod("POST");
    MockHttpServletResponse postResp = new MockHttpServletResponse();

    filter.doFilter(postReq, postResp, filterChain);

    assertEquals(HttpServletResponse.SC_UNAUTHORIZED, postResp.getStatus());
  }

  @Test
  @DisplayName("POST /api/webhook/rutas y GET /api/health pasan sin JWT")
  void webhookAndHealthPasanSinJwt() throws Exception {
    request.setRequestURI("/api/webhook/rutas");
    request.setMethod("POST");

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
        new String[]{
            "/v3/api-docs", "/swagger-ui", "/actuator", "/api/health", "/api/hello",
            "/api/webhook/rutas"
        });

    String refreshToken = Jwts.builder()
        .claim("token_type", "REFRESH")
        .subject("admin")
        .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(secreto)))
        .compact();

    MockHttpServletRequest refreshReq = new MockHttpServletRequest("POST", "/api/camiones");
    refreshReq.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + refreshToken);
    MockHttpServletResponse refreshResp = new MockHttpServletResponse();

    realFilter.doFilter(refreshReq, refreshResp, filterChain);

    assertEquals(HttpServletResponse.SC_UNAUTHORIZED, refreshResp.getStatus());
    verify(filterChain, never()).doFilter(refreshReq, refreshResp);
  }
}
