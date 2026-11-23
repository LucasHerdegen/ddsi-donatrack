package com.donatrack.frontend.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.donatrack.frontend.controllers.AuthController;
import com.donatrack.frontend.forms.TipoCuenta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;

class RegistroPendienteInterceptorTest {

  private RegistroPendienteInterceptor interceptor;
  private MockHttpServletRequest request;
  private MockHttpServletResponse response;

  @BeforeEach
  void setUp() {
    interceptor = new RegistroPendienteInterceptor();
    request = new MockHttpServletRequest();
    response = new MockHttpServletResponse();
  }

  @Test
  @DisplayName("Permite la navegación si no hay sesión")
  void permiteNavegacionSinSesion() throws Exception {
    request.setRequestURI("/home");
    boolean resultado = interceptor.preHandle(request, response, new Object());

    assertTrue(resultado);
  }

  @Test
  @DisplayName("Permite la navegación si la sesión no tiene registro pendiente")
  void permiteNavegacionSinRegistroPendiente() throws Exception {
    MockHttpSession session = new MockHttpSession();
    request.setSession(session);
    request.setRequestURI("/home");

    boolean resultado = interceptor.preHandle(request, response, new Object());

    assertTrue(resultado);
  }

  @Test
  @DisplayName("Redirige a /registro/perfil si intenta ir a /home con registro pendiente")
  void redirigeAHomeConRegistroPendiente() throws Exception {
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(AuthController.ATRIBUTO_REGISTRO, TipoCuenta.PERSONA_DONANTE);
    request.setSession(session);
    request.setRequestURI("/home");

    boolean resultado = interceptor.preHandle(request, response, new Object());

    assertFalse(resultado);
    assertEquals("/registro/perfil", response.getRedirectedUrl());
  }

  @Test
  @DisplayName("Permite rutas bajo /registro aunque el registro esté pendiente")
  void permiteRutasDeRegistro() throws Exception {
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(AuthController.ATRIBUTO_REGISTRO, TipoCuenta.PERSONA_DONANTE);
    request.setSession(session);
    request.setRequestURI("/registro/perfil");

    boolean resultado = interceptor.preHandle(request, response, new Object());

    assertTrue(resultado);
  }

  @Test
  @DisplayName("Permite la ruta /logout para cancelar el registro")
  void permiteRutaLogout() throws Exception {
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(AuthController.ATRIBUTO_REGISTRO, TipoCuenta.PERSONA_DONANTE);
    request.setSession(session);
    request.setRequestURI("/logout");

    boolean resultado = interceptor.preHandle(request, response, new Object());

    assertTrue(resultado);
  }

  @Test
  @DisplayName("Permite recursos estáticos como css o js")
  void permiteRecursosEstaticos() throws Exception {
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(AuthController.ATRIBUTO_REGISTRO, TipoCuenta.PERSONA_DONANTE);
    request.setSession(session);
    request.setRequestURI("/css/styles.css");

    boolean resultado = interceptor.preHandle(request, response, new Object());

    assertTrue(resultado);
  }

  @Test
  @DisplayName("Permite rutas legales y favicon aunque el registro esté pendiente")
  void permiteRutasLegalesYFavicon() throws Exception {
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(AuthController.ATRIBUTO_REGISTRO, TipoCuenta.PERSONA_DONANTE);
    request.setSession(session);

    request.setRequestURI("/legal");
    assertTrue(interceptor.preHandle(request, response, new Object()));

    request.setRequestURI("/privacidad");
    assertTrue(interceptor.preHandle(request, response, new Object()));

    request.setRequestURI("/favicon.svg");
    assertTrue(interceptor.preHandle(request, response, new Object()));
  }
}
