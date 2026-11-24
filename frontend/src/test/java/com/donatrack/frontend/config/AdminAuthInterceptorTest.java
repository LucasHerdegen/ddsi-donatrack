package com.donatrack.frontend.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.donatrack.frontend.controllers.AuthController;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;

class AdminAuthInterceptorTest {

  private AdminAuthInterceptor interceptor;
  private MockHttpServletRequest request;
  private MockHttpServletResponse response;

  @BeforeEach
  void setUp() {
    interceptor = new AdminAuthInterceptor();
    request = new MockHttpServletRequest();
    response = new MockHttpServletResponse();
  }

  @Test
  @DisplayName("Usuario no autenticado (sin sesión) es redirigido a /login")
  void usuarioNoAutenticadoRedirigeALogin() throws Exception {
    boolean resultado = interceptor.preHandle(request, response, new Object());

    assertFalse(resultado);
    assertEquals("/login", response.getRedirectedUrl());
    assertEquals(
        AuthController.MENSAJE_REQUIERE_LOGIN,
        request.getSession(false).getAttribute(AuthController.ATRIBUTO_ADVERTENCIA_LOGIN));
  }

  @Test
  @DisplayName("Usuario con sesión pero sin atributo de sesión es redirigido a /login")
  void usuarioConSesionVaciaRedirigeALogin() throws Exception {
    MockHttpSession session = new MockHttpSession();
    request.setSession(session);

    boolean resultado = interceptor.preHandle(request, response, new Object());

    assertFalse(resultado);
    assertEquals("/login", response.getRedirectedUrl());
    assertEquals(
        AuthController.MENSAJE_REQUIERE_LOGIN,
        session.getAttribute(AuthController.ATRIBUTO_ADVERTENCIA_LOGIN));
  }

  @Test
  @DisplayName("Usuario con rol DONANTE es redirigido a /forbidden")
  void usuarioRolDonanteRedirigeAForbidden() throws Exception {
    MockHttpSession session = new MockHttpSession();
    SesionUsuario sesionUsuario = new SesionUsuario(1L, "donante", "DONANTE", "token");
    session.setAttribute(AuthController.ATRIBUTO_SESION, sesionUsuario);
    request.setSession(session);

    boolean resultado = interceptor.preHandle(request, response, new Object());

    assertFalse(resultado);
    assertEquals("/forbidden", response.getRedirectedUrl());
  }

  @Test
  @DisplayName("Usuario con rol ENTIDAD_BENEFICIARIA es redirigido a /forbidden")
  void usuarioRolEntidadRedirigeAForbidden() throws Exception {
    MockHttpSession session = new MockHttpSession();
    SesionUsuario sesionUsuario = new SesionUsuario(2L, "entidad", "ENTIDAD_BENEFICIARIA", "token");
    session.setAttribute(AuthController.ATRIBUTO_SESION, sesionUsuario);
    request.setSession(session);

    boolean resultado = interceptor.preHandle(request, response, new Object());

    assertFalse(resultado);
    assertEquals("/forbidden", response.getRedirectedUrl());
  }

  @Test
  @DisplayName("Usuario con rol CHOFER es redirigido a /forbidden")
  void usuarioRolChoferRedirigeAForbidden() throws Exception {
    MockHttpSession session = new MockHttpSession();
    SesionUsuario sesionUsuario = new SesionUsuario(21L, "carlos.chofer", "CHOFER", "token");
    session.setAttribute(AuthController.ATRIBUTO_SESION, sesionUsuario);
    request.setSession(session);

    boolean resultado = interceptor.preHandle(request, response, new Object());

    assertFalse(resultado);
    assertEquals("/forbidden", response.getRedirectedUrl());
  }

  @Test
  @DisplayName("Usuario con rol ADMIN tiene acceso permitido")
  void usuarioRolAdminAccesoPermitido() throws Exception {
    MockHttpSession session = new MockHttpSession();
    SesionUsuario sesionUsuario = new SesionUsuario(3L, "admin", "ADMIN", "token");
    session.setAttribute(AuthController.ATRIBUTO_SESION, sesionUsuario);
    request.setSession(session);

    boolean resultado = interceptor.preHandle(request, response, new Object());

    assertTrue(resultado);
  }

  @Test
  @DisplayName("Usuario con rol ADMINISTRADOR tiene acceso permitido")
  void usuarioRolAdministradorAccesoPermitido() throws Exception {
    MockHttpSession session = new MockHttpSession();
    SesionUsuario sesionUsuario = new SesionUsuario(4L, "administrador", "ADMINISTRADOR", "token");
    session.setAttribute(AuthController.ATRIBUTO_SESION, sesionUsuario);
    request.setSession(session);

    boolean resultado = interceptor.preHandle(request, response, new Object());

    assertTrue(resultado);
  }
}

