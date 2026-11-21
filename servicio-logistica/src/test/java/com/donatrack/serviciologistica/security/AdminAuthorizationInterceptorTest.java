package com.donatrack.serviciologistica.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.donatrack.serviciologistica.controllers.CamionController;
import com.donatrack.serviciologistica.controllers.TelemetriaController;
import com.donatrack.serviciologistica.dtos.camiones.CamionQuery;
import com.donatrack.serviciologistica.services.CamionService;
import com.donatrack.serviciologistica.services.CoordenadaService;
import com.donatrack.serviciologistica.services.TelemetriaService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.method.HandlerMethod;

class AdminAuthorizationInterceptorTest {

  private AdminAuthorizationInterceptor interceptor;
  private MockHttpServletRequest request;
  private MockHttpServletResponse response;
  private HandlerMethod camionGetHandler;
  private HandlerMethod seguimientoHandler;

  @BeforeEach
  void setUp() throws Exception {
    interceptor = new AdminAuthorizationInterceptor();
    request = new MockHttpServletRequest();
    response = new MockHttpServletResponse();

    CamionController camionController = new CamionController(mock(CamionService.class));
    camionGetHandler = new HandlerMethod(
        camionController,
        CamionController.class.getMethod("getCamiones", CamionQuery.class));

    TelemetriaController telemetriaController = new TelemetriaController(
        mock(CoordenadaService.class), mock(TelemetriaService.class));
    seguimientoHandler = new HandlerMethod(
        telemetriaController,
        TelemetriaController.class.getMethod("getSeguimiento", Long.class));
  }

  private Claims claimsConRol(String rol) {
    Claims claims = mock(Claims.class);
    when(claims.get("rol", String.class)).thenReturn(rol);
    return claims;
  }

  @Test
  @DisplayName("Happy Path: rol ADMIN puede acceder a CamionController (@SoloAdmin)")
  void rolAdminPermiteAccesoCamiones() throws Exception {
    request.setAttribute("jwtClaims", claimsConRol("ADMIN"));

    boolean permitido = interceptor.preHandle(request, response, camionGetHandler);

    assertTrue(permitido);
    assertEquals(HttpServletResponse.SC_OK, response.getStatus());
  }

  @Test
  @DisplayName("Failing Path: rol DONANTE recibe 403 Forbidden en CamionController (@SoloAdmin)")
  void rolDonanteRechazadoCon403EnCamiones() throws Exception {
    request.setAttribute("jwtClaims", claimsConRol("DONANTE"));

    boolean permitido = interceptor.preHandle(request, response, camionGetHandler);

    assertFalse(permitido);
    assertEquals(HttpServletResponse.SC_FORBIDDEN, response.getStatus());
  }

  @Test
  @DisplayName("Failing Path: petición sin jwtClaims recibe 403 Forbidden en @SoloAdmin")
  void sinClaimsRechazadoCon403() throws Exception {
    boolean permitido = interceptor.preHandle(request, response, camionGetHandler);

    assertFalse(permitido);
    assertEquals(HttpServletResponse.SC_FORBIDDEN, response.getStatus());
  }

  @Test
  @DisplayName("Happy Path: rol DONANTE puede consultar seguimiento de telemetría (no @SoloAdmin)")
  void rolDonantePuedeConsultarSeguimiento() throws Exception {
    request.setAttribute("jwtClaims", claimsConRol("DONANTE"));

    boolean permitido = interceptor.preHandle(request, response, seguimientoHandler);

    assertTrue(permitido);
    assertEquals(HttpServletResponse.SC_OK, response.getStatus());
  }
}
