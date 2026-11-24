package com.donatrack.serviciodonaciones.security;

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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JwtAuthenticationFilterTest {

  private JwtUtils jwtUtils;
  private JwtAuthenticationFilter filter;
  private FilterChain filterChain;
  private MockHttpServletRequest request;
  private MockHttpServletResponse response;

  @BeforeEach
  void setUp() {
    jwtUtils = mock(JwtUtils.class);
    filter = new JwtAuthenticationFilter(jwtUtils, new String[]{"/v3/api-docs", "/swagger-ui", "/actuator"});
    filterChain = mock(FilterChain.class);
    request = new MockHttpServletRequest();
    response = new MockHttpServletResponse();
  }

  @Test
  @DisplayName("Petición sin header Authorization retorna 401 Unauthorized y no continúa")
  void requestSinAuthHeaderRetorna401() throws Exception {
    request.setRequestURI("/api/donaciones");
    request.setMethod("POST");

    filter.doFilter(request, response, filterChain);

    assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
    verify(filterChain, never()).doFilter(request, response);
  }

  @Test
  @DisplayName("Petición con header Authorization que no empieza con Bearer retorna 401 Unauthorized")
  void requestConAuthHeaderInvalidoRetorna401() throws Exception {
    request.setRequestURI("/api/donaciones");
    request.setMethod("POST");
    request.addHeader(HttpHeaders.AUTHORIZATION, "Basic user:pass");

    filter.doFilter(request, response, filterChain);

    assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
    verify(filterChain, never()).doFilter(request, response);
  }

  @Test
  @DisplayName("Petición con token expirado o inválido retorna 401 Unauthorized")
  void requestConTokenExpiradoRetorna401() throws Exception {
    request.setRequestURI("/api/donaciones");
    request.setMethod("POST");
    request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer token_expirado");

    when(jwtUtils.validateAndGetClaims("token_expirado")).thenThrow(new JwtException("Token expired"));

    filter.doFilter(request, response, filterChain);

    assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
    verify(filterChain, never()).doFilter(request, response);
  }

  @Test
  @DisplayName("Petición con token válido permite el paso y setea atributos de claims")
  void requestConTokenValidoContinua() throws Exception {
    request.setRequestURI("/api/donaciones");
    request.setMethod("POST");
    request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer token_valido");

    Claims claims = mock(Claims.class);
    when(claims.getSubject()).thenReturn("123");
    when(jwtUtils.validateAndGetClaims("token_valido")).thenReturn(claims);

    filter.doFilter(request, response, filterChain);

    assertEquals(HttpServletResponse.SC_OK, response.getStatus());
    verify(filterChain).doFilter(request, response);
    assertEquals(claims, request.getAttribute("jwtClaims"));
    assertEquals("123", request.getAttribute("jwtUserId"));
  }

  @Test
  @DisplayName("Petición a /graphql sin token retorna 401 y con token válido continúa")
  void requestAGraphqlExigeTokenValido() throws Exception {
    JwtAuthenticationFilter filterConGraphql = new JwtAuthenticationFilter(
        jwtUtils,
        new String[] {"/v3/api-docs", "/swagger-ui", "/actuator", "/graphiql"});
    request.setRequestURI("/graphql");
    request.setMethod("POST");

    filterConGraphql.doFilter(request, response, filterChain);

    assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
    verify(filterChain, never()).doFilter(request, response);

    MockHttpServletRequest authReq = new MockHttpServletRequest("POST", "/graphql");
    authReq.addHeader(HttpHeaders.AUTHORIZATION, "Bearer token_gql");
    MockHttpServletResponse authResp = new MockHttpServletResponse();
    Claims claims = mock(Claims.class);
    when(claims.getSubject()).thenReturn("17");
    when(jwtUtils.validateAndGetClaims("token_gql")).thenReturn(claims);

    filterConGraphql.doFilter(authReq, authResp, filterChain);

    assertEquals(HttpServletResponse.SC_OK, authResp.getStatus());
    verify(filterChain).doFilter(authReq, authResp);
  }

  @Test
  @DisplayName("GET /donaciones exige JWT mientras GET /necesidades sigue público")
  void getDonacionesEntidadExigeTokenYNecesidadesSiguePublico() throws Exception {
    MockHttpServletRequest donacionesReq =
        new MockHttpServletRequest("GET", "/api/entidades-beneficiarias/17/donaciones");
    MockHttpServletResponse donacionesResp = new MockHttpServletResponse();

    filter.doFilter(donacionesReq, donacionesResp, filterChain);

    assertEquals(HttpServletResponse.SC_UNAUTHORIZED, donacionesResp.getStatus());
    verify(filterChain, never()).doFilter(donacionesReq, donacionesResp);

    MockHttpServletRequest necesidadesReq =
        new MockHttpServletRequest("GET", "/api/entidades-beneficiarias/17/necesidades");
    MockHttpServletResponse necesidadesResp = new MockHttpServletResponse();

    filter.doFilter(necesidadesReq, necesidadesResp, filterChain);

    assertEquals(HttpServletResponse.SC_OK, necesidadesResp.getStatus());
    verify(filterChain).doFilter(necesidadesReq, necesidadesResp);
  }
}

