package com.donatrack.serviciodonaciones.security;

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

  @Test
  @DisplayName("GET /api/donaciones/segmentadas?estado=ENTREGADA pasa sin token y carga claims si hay JWT")
  void getSegmentadasEntregadasPermiteAnonimoYParseaJwtSiExiste() throws Exception {
    MockHttpServletRequest anonReq =
        new MockHttpServletRequest("GET", "/api/donaciones/segmentadas");
    anonReq.addParameter("estado", "ENTREGADA");
    MockHttpServletResponse anonResp = new MockHttpServletResponse();

    filter.doFilter(anonReq, anonResp, filterChain);

    assertEquals(HttpServletResponse.SC_OK, anonResp.getStatus());
    verify(filterChain).doFilter(anonReq, anonResp);
    assertEquals(null, anonReq.getAttribute("jwtClaims"));

    MockHttpServletRequest authReq =
        new MockHttpServletRequest("GET", "/api/donaciones/segmentadas");
    authReq.addParameter("estado", "ENTREGADA");
    authReq.addHeader(HttpHeaders.AUTHORIZATION, "Bearer token_admin");
    MockHttpServletResponse authResp = new MockHttpServletResponse();
    Claims claims = mock(Claims.class);
    when(claims.getSubject()).thenReturn("1");
    when(jwtUtils.validateAndGetClaims("token_admin")).thenReturn(claims);

    filter.doFilter(authReq, authResp, filterChain);

    assertEquals(HttpServletResponse.SC_OK, authResp.getStatus());
    verify(filterChain).doFilter(authReq, authResp);
    assertEquals(claims, authReq.getAttribute("jwtClaims"));
  }

  @Test
  @DisplayName("GET /api/donaciones/segmentadas internas o por ID sin token retornan 401")
  void getSegmentadasInternasOPorIdExigenJwt() throws Exception {
    MockHttpServletRequest depositoReq =
        new MockHttpServletRequest("GET", "/api/donaciones/segmentadas");
    depositoReq.addParameter("estado", "EN_DEPOSITO");
    MockHttpServletResponse depositoResp = new MockHttpServletResponse();

    filter.doFilter(depositoReq, depositoResp, filterChain);

    assertEquals(HttpServletResponse.SC_UNAUTHORIZED, depositoResp.getStatus());
    verify(filterChain, never()).doFilter(depositoReq, depositoResp);

    MockHttpServletRequest conDonanteReq =
        new MockHttpServletRequest("GET", "/api/donaciones/segmentadas");
    conDonanteReq.addParameter("estado", "ENTREGADA");
    conDonanteReq.addParameter("donanteId", "3");
    MockHttpServletResponse conDonanteResp = new MockHttpServletResponse();

    filter.doFilter(conDonanteReq, conDonanteResp, filterChain);

    assertEquals(HttpServletResponse.SC_UNAUTHORIZED, conDonanteResp.getStatus());
    verify(filterChain, never()).doFilter(conDonanteReq, conDonanteResp);

    MockHttpServletRequest byIdReq =
        new MockHttpServletRequest("GET", "/api/donaciones/segmentadas/22");
    MockHttpServletResponse byIdResp = new MockHttpServletResponse();

    filter.doFilter(byIdReq, byIdResp, filterChain);

    assertEquals(HttpServletResponse.SC_UNAUTHORIZED, byIdResp.getStatus());
    verify(filterChain, never()).doFilter(byIdReq, byIdResp);
  }

  @Test
  @DisplayName("Petición con refresh token firmado retorna 401 Unauthorized")
  void requestConRefreshTokenRetorna401() throws Exception {
    String secreto =
        "oUmDLUfDCp9OiWe2YkbmiL6ISaL4O/ufhLT6E2lEHbI3im6nrMFaNLN6IL/GiB/JJP2lM2GdOTvA+yopUW/7Ew==";
    JwtUtils realJwtUtils = new JwtUtils();
    ReflectionTestUtils.setField(realJwtUtils, "jwtSecret", secreto);
    JwtAuthenticationFilter realFilter = new JwtAuthenticationFilter(
        realJwtUtils, new String[]{"/v3/api-docs", "/swagger-ui", "/actuator"});

    String refreshToken = Jwts.builder()
        .claim("token_type", "REFRESH")
        .subject("admin")
        .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(secreto)))
        .compact();

    MockHttpServletRequest refreshReq = new MockHttpServletRequest("POST", "/api/donaciones");
    refreshReq.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + refreshToken);
    MockHttpServletResponse refreshResp = new MockHttpServletResponse();

    realFilter.doFilter(refreshReq, refreshResp, filterChain);

    assertEquals(HttpServletResponse.SC_UNAUTHORIZED, refreshResp.getStatus());
    verify(filterChain, never()).doFilter(refreshReq, refreshResp);
  }
}

