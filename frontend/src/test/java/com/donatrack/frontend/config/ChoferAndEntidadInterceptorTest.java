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

class ChoferAndEntidadInterceptorTest {

  private ChoferAuthInterceptor choferInterceptor;
  private EntidadAuthInterceptor entidadInterceptor;
  private MockHttpServletRequest request;
  private MockHttpServletResponse response;

  @BeforeEach
  void setUp() {
    choferInterceptor = new ChoferAuthInterceptor();
    entidadInterceptor = new EntidadAuthInterceptor();
    request = new MockHttpServletRequest();
    response = new MockHttpServletResponse();
  }

  private void asignarSesion(String rol) {
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(
        AuthController.ATRIBUTO_SESION, new SesionUsuario(10L, "usuario", rol, "jwt"));
    request.setSession(session);
  }

  @Test
  @DisplayName("ChoferAuthInterceptor redirige a /login si no hay sesión")
  void choferInterceptorSinSesionRedirigeALogin() throws Exception {
    assertFalse(choferInterceptor.preHandle(request, response, new Object()));
    assertEquals("/login", response.getRedirectedUrl());
    assertEquals(
        AuthController.MENSAJE_REQUIERE_LOGIN,
        request.getSession(false).getAttribute(AuthController.ATRIBUTO_ADVERTENCIA_LOGIN));
  }

  @Test
  @DisplayName("ChoferAuthInterceptor redirige a /forbidden para DONANTE y ENTIDAD")
  void choferInterceptorRechazaOtrosRoles() throws Exception {
    asignarSesion("DONANTE");
    assertFalse(choferInterceptor.preHandle(request, response, new Object()));
    assertEquals("/forbidden", response.getRedirectedUrl());

    MockHttpServletResponse responseEntidad = new MockHttpServletResponse();
    asignarSesion("ENTIDAD_BENEFICIARIA");
    assertFalse(choferInterceptor.preHandle(request, responseEntidad, new Object()));
    assertEquals("/forbidden", responseEntidad.getRedirectedUrl());
  }

  @Test
  @DisplayName("ChoferAuthInterceptor permite acceso a CHOFER, ROLE_CHOFER y ADMIN")
  void choferInterceptorPermiteChoferYAdmin() throws Exception {
    asignarSesion("CHOFER");
    assertTrue(choferInterceptor.preHandle(request, response, new Object()));

    asignarSesion("ROLE_CHOFER");
    assertTrue(choferInterceptor.preHandle(request, response, new Object()));

    asignarSesion("ADMIN");
    assertTrue(choferInterceptor.preHandle(request, response, new Object()));
  }

  @Test
  @DisplayName(
      "EntidadAuthInterceptor redirige a /login sin sesión y /forbidden para CHOFER, DONANTE y ADMIN")
  void entidadInterceptorBloqueaNoAutorizados() throws Exception {
    assertFalse(entidadInterceptor.preHandle(request, response, new Object()));
    assertEquals("/login", response.getRedirectedUrl());
    assertEquals(
        AuthController.MENSAJE_REQUIERE_LOGIN,
        request.getSession(false).getAttribute(AuthController.ATRIBUTO_ADVERTENCIA_LOGIN));

    MockHttpServletResponse responseChofer = new MockHttpServletResponse();
    asignarSesion("CHOFER");
    assertFalse(entidadInterceptor.preHandle(request, responseChofer, new Object()));
    assertEquals("/forbidden", responseChofer.getRedirectedUrl());

    MockHttpServletResponse responseDonante = new MockHttpServletResponse();
    asignarSesion("DONANTE");
    assertFalse(entidadInterceptor.preHandle(request, responseDonante, new Object()));
    assertEquals("/forbidden", responseDonante.getRedirectedUrl());

    MockHttpServletResponse responseAdmin = new MockHttpServletResponse();
    asignarSesion("ADMIN");
    assertFalse(entidadInterceptor.preHandle(request, responseAdmin, new Object()));
    assertEquals("/forbidden", responseAdmin.getRedirectedUrl());
  }

  @Test
  @DisplayName("EntidadAuthInterceptor permite acceso exclusivamente a ENTIDAD_BENEFICIARIA")
  void entidadInterceptorPermiteSoloEntidadBeneficiaria() throws Exception {
    asignarSesion("ENTIDAD_BENEFICIARIA");
    assertTrue(entidadInterceptor.preHandle(request, response, new Object()));

    asignarSesion("ROLE_ENTIDAD_BENEFICIARIA");
    assertTrue(entidadInterceptor.preHandle(request, response, new Object()));
  }
}
