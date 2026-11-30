package com.donatrack.serviciologistica.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.donatrack.serviciologistica.controllers.CamionController;
import com.donatrack.serviciologistica.controllers.EntregasController;
import com.donatrack.serviciologistica.controllers.TelemetriaController;
import com.donatrack.serviciologistica.dtos.camiones.CamionQuery;
import com.donatrack.serviciologistica.dtos.entregas.EntregaConfirmadaDto;
import com.donatrack.serviciologistica.dtos.entregas.EntregaFallidaRequestDto;
import com.donatrack.serviciologistica.services.CamionService;
import com.donatrack.serviciologistica.services.CoordenadaService;
import com.donatrack.serviciologistica.services.EntregasService;
import com.donatrack.serviciologistica.services.TelemetriaService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletResponse;
import org.bson.types.ObjectId;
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
  private HandlerMethod panelChoferHandler;
  private HandlerMethod empezarTrasladoHandler;
  private HandlerMethod registrarFallaHandler;
  private HandlerMethod cargarFotosHandler;
  private HandlerMethod regresarDepositoHandler;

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
        TelemetriaController.class.getMethod("getSeguimiento", Long.class, Claims.class));

    EntregasController entregasController = new EntregasController(mock(EntregasService.class));
    panelChoferHandler = new HandlerMethod(
        entregasController,
        EntregasController.class.getMethod("obtenerRutasChofer"));
    empezarTrasladoHandler = new HandlerMethod(
        entregasController,
        EntregasController.class.getMethod("empezarTraslado", ObjectId.class));
    registrarFallaHandler = new HandlerMethod(
        entregasController,
        EntregasController.class.getMethod(
            "registrarFalla", Long.class, EntregaFallidaRequestDto.class, Claims.class));
    cargarFotosHandler = new HandlerMethod(
        entregasController,
        EntregasController.class.getMethod(
            "cargarFotos", Long.class, EntregaConfirmadaDto.class, Claims.class));
    regresarDepositoHandler = new HandlerMethod(
        entregasController,
        EntregasController.class.getMethod("regresarDeposito", Long.class));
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
  @DisplayName("Failing Path: rol CHOFER recibe 403 Forbidden en CamionController y regresarDeposito")
  void rolChoferRechazadoCon403EnRutasAdmin() throws Exception {
    request.setAttribute("jwtClaims", claimsConRol("CHOFER"));

    assertFalse(interceptor.preHandle(request, response, camionGetHandler));
    assertEquals(HttpServletResponse.SC_FORBIDDEN, response.getStatus());

    MockHttpServletResponse responseDeposito = new MockHttpServletResponse();
    assertFalse(interceptor.preHandle(request, responseDeposito, regresarDepositoHandler));
    assertEquals(HttpServletResponse.SC_FORBIDDEN, responseDeposito.getStatus());
  }

  @Test
  @DisplayName("Failing Path: petición sin jwtClaims recibe 403 Forbidden en @SoloAdmin")
  void sinClaimsRechazadoCon403() throws Exception {
    boolean permitido = interceptor.preHandle(request, response, camionGetHandler);

    assertFalse(permitido);
    assertEquals(HttpServletResponse.SC_FORBIDDEN, response.getStatus());
  }

  @Test
  @DisplayName("Happy Path: DONANTE, ENTIDAD, CHOFER y ADMIN pueden consultar seguimiento y sin claims retorna 403")
  void seguimientoPermiteRolesValidosYRechazaSinClaims() throws Exception {
    assertFalse(interceptor.preHandle(request, response, seguimientoHandler));
    assertEquals(HttpServletResponse.SC_FORBIDDEN, response.getStatus());

    request.setAttribute("jwtClaims", claimsConRol("DONANTE"));
    assertTrue(interceptor.preHandle(request, new MockHttpServletResponse(), seguimientoHandler));

    request.setAttribute("jwtClaims", claimsConRol("ENTIDAD_BENEFICIARIA"));
    assertTrue(interceptor.preHandle(request, new MockHttpServletResponse(), seguimientoHandler));

    request.setAttribute("jwtClaims", claimsConRol("CHOFER"));
    assertTrue(interceptor.preHandle(request, new MockHttpServletResponse(), seguimientoHandler));

    request.setAttribute("jwtClaims", claimsConRol("ADMIN"));
    assertTrue(interceptor.preHandle(request, new MockHttpServletResponse(), seguimientoHandler));
  }

  @Test
  @DisplayName("Happy Path: CHOFER y ADMIN pueden iniciar traslado y ver panel de rutas")
  void choferYAdminPuedenIniciarTrasladoYVerPanel() throws Exception {
    request.setAttribute("jwtClaims", claimsConRol("CHOFER"));
    assertTrue(interceptor.preHandle(request, response, empezarTrasladoHandler));
    assertTrue(interceptor.preHandle(request, response, panelChoferHandler));

    request.setAttribute("jwtClaims", claimsConRol("ROLE_CHOFER"));
    assertTrue(interceptor.preHandle(request, response, empezarTrasladoHandler));

    request.setAttribute("jwtClaims", claimsConRol("ADMIN"));
    assertTrue(interceptor.preHandle(request, response, empezarTrasladoHandler));
    assertTrue(interceptor.preHandle(request, response, panelChoferHandler));
  }

  @Test
  @DisplayName("Failing Path: DONANTE y ENTIDAD_BENEFICIARIA reciben 403 al iniciar traslado")
  void donanteYEntidadRechazadosAlIniciarTraslado() throws Exception {
    request.setAttribute("jwtClaims", claimsConRol("DONANTE"));
    assertFalse(interceptor.preHandle(request, response, empezarTrasladoHandler));
    assertEquals(HttpServletResponse.SC_FORBIDDEN, response.getStatus());

    MockHttpServletResponse responseEntidad = new MockHttpServletResponse();
    request.setAttribute("jwtClaims", claimsConRol("ENTIDAD_BENEFICIARIA"));
    assertFalse(interceptor.preHandle(request, responseEntidad, empezarTrasladoHandler));
    assertEquals(HttpServletResponse.SC_FORBIDDEN, responseEntidad.getStatus());
  }

  @Test
  @DisplayName("Happy Path: CHOFER, ENTIDAD_BENEFICIARIA y ADMIN pueden registrar falla de entrega")
  void rolesPermitidosEnRegistrarFalla() throws Exception {
    request.setAttribute("jwtClaims", claimsConRol("CHOFER"));
    assertTrue(interceptor.preHandle(request, response, registrarFallaHandler));

    request.setAttribute("jwtClaims", claimsConRol("ENTIDAD_BENEFICIARIA"));
    assertTrue(interceptor.preHandle(request, response, registrarFallaHandler));

    request.setAttribute("jwtClaims", claimsConRol("ADMIN"));
    assertTrue(interceptor.preHandle(request, response, registrarFallaHandler));
  }

  @Test
  @DisplayName("Failing Path: DONANTE recibe 403 al intentar registrar falla de entrega")
  void donanteRechazadoEnRegistrarFalla() throws Exception {
    request.setAttribute("jwtClaims", claimsConRol("DONANTE"));

    assertFalse(interceptor.preHandle(request, response, registrarFallaHandler));
    assertEquals(HttpServletResponse.SC_FORBIDDEN, response.getStatus());
  }

  @Test
  @DisplayName("Happy Path y Failing Path: cargarFotos permite ENTIDAD/ADMIN y rechaza CHOFER/DONANTE")
  void rbacCargarFotos() throws Exception {
    request.setAttribute("jwtClaims", claimsConRol("ENTIDAD_BENEFICIARIA"));
    assertTrue(interceptor.preHandle(request, response, cargarFotosHandler));

    request.setAttribute("jwtClaims", claimsConRol("ADMIN"));
    assertTrue(interceptor.preHandle(request, response, cargarFotosHandler));

    MockHttpServletResponse responseChofer = new MockHttpServletResponse();
    request.setAttribute("jwtClaims", claimsConRol("CHOFER"));
    assertFalse(interceptor.preHandle(request, responseChofer, cargarFotosHandler));
    assertEquals(HttpServletResponse.SC_FORBIDDEN, responseChofer.getStatus());

    MockHttpServletResponse responseDonante = new MockHttpServletResponse();
    request.setAttribute("jwtClaims", claimsConRol("DONANTE"));
    assertFalse(interceptor.preHandle(request, responseDonante, cargarFotosHandler));
    assertEquals(HttpServletResponse.SC_FORBIDDEN, responseDonante.getStatus());
  }
}
