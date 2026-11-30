package com.donatrack.servicionotificaciones.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.servicionotificaciones.dto.Security.JwtAuthenticationFilter;
import com.donatrack.servicionotificaciones.dto.Security.JwtUtils;
import io.jsonwebtoken.Claims;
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

  private static final String SECRETO =
      "ZG9uYXRyYWNrLXRlc3Qtand0LXNlY3JldC1rZXktMjAyNg==";

  private JwtUtils jwtUtils;
  private JwtAuthenticationFilter filter;
  private FilterChain filterChain;
  private MockHttpServletRequest request;
  private MockHttpServletResponse response;

  @BeforeEach
  void setUp() {
    jwtUtils = new JwtUtils();
    ReflectionTestUtils.setField(jwtUtils, "jwtSecret", SECRETO);
    filter = new JwtAuthenticationFilter(
        jwtUtils,
        new String[]{
            "/v3/api-docs", "/swagger-ui", "/actuator", "/api/health",
            "/api/notificaciones/estados"
        });
    filterChain = mock(FilterChain.class);
    request = new MockHttpServletRequest();
    response = new MockHttpServletResponse();
  }

  @Test
  @DisplayName("POST /api/notificaciones/{id} sin token retorna 401 Unauthorized")
  void postNotificacionesSinTokenRetorna401() throws Exception {
    request.setRequestURI("/api/notificaciones/3");
    request.setMethod("POST");

    filter.doFilter(request, response, filterChain);

    assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
    verify(filterChain, never()).doFilter(request, response);
  }

  @Test
  @DisplayName("POST /api/notificaciones/{id}/leer sin token retorna 401 Unauthorized")
  void marcarComoLeidaSinTokenRetorna401() throws Exception {
    request.setRequestURI("/api/notificaciones/10/leer");
    request.setMethod("POST");

    filter.doFilter(request, response, filterChain);

    assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
    verify(filterChain, never()).doFilter(request, response);
  }

  @Test
  @DisplayName("POST /api/notificaciones/donante/donaciones sin token retorna 401 Unauthorized")
  void notificarDonacionSinTokenRetorna401() throws Exception {
    request.setRequestURI("/api/notificaciones/donante/donaciones");
    request.setMethod("POST");

    filter.doFilter(request, response, filterChain);

    assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
    verify(filterChain, never()).doFilter(request, response);
  }

  @Test
  @DisplayName("Petición con refresh token firmado retorna 401 Unauthorized")
  void refreshTokenRetorna401() throws Exception {
    String refreshToken = Jwts.builder()
        .claim("token_type", "REFRESH")
        .subject("admin")
        .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRETO)))
        .compact();

    request.setRequestURI("/api/notificaciones/3");
    request.setMethod("GET");
    request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + refreshToken);

    filter.doFilter(request, response, filterChain);

    assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
    verify(filterChain, never()).doFilter(request, response);
  }

  @Test
  @DisplayName("GET /api/health y webhooks en /api/notificaciones/estados pasan el filtro JWT")
  void healthYWebhooksExcluidosDeJwt() throws Exception {
    request.setRequestURI("/api/health");
    request.setMethod("GET");
    filter.doFilter(request, response, filterChain);
    assertEquals(HttpServletResponse.SC_OK, response.getStatus());

    MockHttpServletRequest webhookReq =
        new MockHttpServletRequest("POST", "/api/notificaciones/estados/email");
    MockHttpServletResponse webhookResp = new MockHttpServletResponse();
    filter.doFilter(webhookReq, webhookResp, filterChain);
    assertEquals(HttpServletResponse.SC_OK, webhookResp.getStatus());
    verify(filterChain).doFilter(request, response);
    verify(filterChain).doFilter(webhookReq, webhookResp);
  }

  @Test
  @DisplayName("Access token válido propaga jwtClaims y continúa")
  void accessTokenValidoContinua() throws Exception {
    JwtUtils mockedUtils = mock(JwtUtils.class);
    JwtAuthenticationFilter filterWithMock = new JwtAuthenticationFilter(
        mockedUtils,
        new String[]{"/api/health"});
    Claims claims = mock(Claims.class);
    when(claims.getSubject()).thenReturn("3");
    when(mockedUtils.validateAndGetClaims("valid-token")).thenReturn(claims);

    request.setRequestURI("/api/notificaciones/3");
    request.setMethod("POST");
    request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer valid-token");

    filterWithMock.doFilter(request, response, filterChain);

    assertEquals(HttpServletResponse.SC_OK, response.getStatus());
    assertEquals(claims, request.getAttribute("jwtClaims"));
    verify(filterChain).doFilter(request, response);
  }
}
