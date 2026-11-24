package com.donatrack.frontend.controllers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.frontend.config.RestClientConfig;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.SesionExpiradaException;
import com.donatrack.frontend.forms.TipoCuenta;
import com.donatrack.frontend.services.AutenticacionService;
import com.donatrack.frontend.services.DonacionesService;
import com.donatrack.frontend.services.DonanteService;
import com.sun.net.httpserver.HttpServer;
import jakarta.servlet.http.HttpSession;
import java.net.InetSocketAddress;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private AutenticacionService autenticacionService;

  @MockitoBean
  private DonacionesService donacionesService;

  @MockitoBean
  private DonanteService donanteService;

  @Test
  @DisplayName("Registro por Admin: preserva la sesion admin y guarda sesion del nuevo usuario")
  void adminRegistraPersonaDonantePaso1PreservaSesionAdmin() throws Exception {
    MockHttpSession session = new MockHttpSession();
    SesionUsuario sesionAdmin = new SesionUsuario(1L, "admin", "ADMIN", "jwt-admin");
    session.setAttribute(AuthController.ATRIBUTO_SESION, sesionAdmin);

    SesionUsuario sesionNuevo = new SesionUsuario(50L, "donanteNuevo", "DONANTE", "jwt-nuevo");
    when(autenticacionService.registrar(
        "donanteNuevo", "donante@test.com", "Password123!", "DONANTE"))
        .thenReturn(sesionNuevo);

    MvcResult result = mockMvc.perform(post("/registro")
            .session(session)
            .param("username", "donanteNuevo")
            .param("email", "donante@test.com")
            .param("password", "Password123!")
            .param("confirmacionPassword", "Password123!")
            .param("tipoCuenta", "PERSONA_DONANTE"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/registro/perfil"))
        .andReturn();

    HttpSession resSession = result.getRequest().getSession();
    assertThat(resSession).isNotNull();
    assertThat(resSession.getAttribute(AuthController.ATRIBUTO_SESION)).isEqualTo(sesionAdmin);
    assertThat(resSession.getAttribute(AuthController.ATRIBUTO_SESION_ADMIN))
        .isEqualTo(sesionAdmin);
    assertThat(resSession.getAttribute(AuthController.ATRIBUTO_SESION_NUEVO_USUARIO))
        .isEqualTo(sesionNuevo);
    assertThat(resSession.getAttribute(AuthController.ATRIBUTO_REGISTRO))
        .isEqualTo(TipoCuenta.PERSONA_DONANTE);
  }

  @Test
  @DisplayName("Registro por Admin: perfil redirige a /donantes y restaura admin")
  void adminCompletaPerfilPersonaDonanteRedirigeHaciaDonantes() throws Exception {
    MockHttpSession session = new MockHttpSession();
    SesionUsuario sesionAdmin = new SesionUsuario(1L, "admin", "ADMIN", "jwt-admin");
    SesionUsuario sesionNuevo = new SesionUsuario(50L, "donanteNuevo", "DONANTE", "jwt-nuevo");

    session.setAttribute(AuthController.ATRIBUTO_SESION, sesionAdmin);
    session.setAttribute(AuthController.ATRIBUTO_SESION_ADMIN, sesionAdmin);
    session.setAttribute(AuthController.ATRIBUTO_SESION_NUEVO_USUARIO, sesionNuevo);
    session.setAttribute(AuthController.ATRIBUTO_REGISTRO, TipoCuenta.PERSONA_DONANTE);

    MvcResult result = mockMvc.perform(post("/registro/perfil/persona")
            .session(session)
            .param("nombre", "Carlos")
            .param("apellido", "Gomez")
            .param("fechaNacimiento", "1990-01-01")
            .param("documento", "35123456")
            .param("genero", "MASCULINO")
            .param("ubicacion.provincia", "CIUDAD_AUTONOMA_DE_BUENOS_AIRES")
            .param("ubicacion.ciudad", "CABA")
            .param("ubicacion.barrio", "Palermo")
            .param("ubicacion.calle", "Av. Santa Fe")
            .param("ubicacion.altura", "1234")
            .param("ubicacion.latitud", "-34.6037")
            .param("ubicacion.longitud", "-58.3816"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/donantes?seleccionadoId=50"))
        .andExpect(flash().attribute("mensajeExito",
            "Persona donante 'Carlos Gomez' registrada correctamente en el directorio."))
        .andReturn();

    verify(donacionesService).registrarPersonaDonante(any(), eq(sesionNuevo));

    HttpSession resSession = result.getRequest().getSession();
    assertThat(resSession).isNotNull();
    assertThat(resSession.getAttribute(AuthController.ATRIBUTO_SESION)).isEqualTo(sesionAdmin);
    assertThat(resSession.getAttribute(AuthController.ATRIBUTO_SESION_ADMIN)).isNull();
    assertThat(resSession.getAttribute(AuthController.ATRIBUTO_SESION_NUEVO_USUARIO)).isNull();
    assertThat(resSession.getAttribute(AuthController.ATRIBUTO_REGISTRO)).isNull();
  }

  @Test
  @DisplayName("Registro Anonimo: al completar perfil redirige a /home y queda logueado")
  void anonimoCompletaPerfilPersonaDonanteRedirigeHaciaHome() throws Exception {
    MockHttpSession session = new MockHttpSession();
    SesionUsuario sesionNuevo = new SesionUsuario(60L, "anonimo", "DONANTE", "jwt-anonimo");

    session.setAttribute(AuthController.ATRIBUTO_SESION, sesionNuevo);
    session.setAttribute(AuthController.ATRIBUTO_REGISTRO, TipoCuenta.PERSONA_DONANTE);

    MvcResult result = mockMvc.perform(post("/registro/perfil/persona")
            .session(session)
            .param("nombre", "Laura")
            .param("apellido", "Diaz")
            .param("fechaNacimiento", "1992-03-15")
            .param("documento", "36123456")
            .param("genero", "FEMENINO")
            .param("ubicacion.provincia", "CIUDAD_AUTONOMA_DE_BUENOS_AIRES")
            .param("ubicacion.ciudad", "CABA")
            .param("ubicacion.barrio", "Belgrano")
            .param("ubicacion.calle", "Cabildo")
            .param("ubicacion.altura", "2000")
            .param("ubicacion.latitud", "-34.6037")
            .param("ubicacion.longitud", "-58.3816"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/home"))
        .andExpect(flash().attribute("mensaje",
            "Tu cuenta se creó correctamente. Ya estás dentro."))
        .andReturn();

    verify(donacionesService).registrarPersonaDonante(any(), eq(sesionNuevo));

    HttpSession resSession = result.getRequest().getSession();
    assertThat(resSession).isNotNull();
    assertThat(resSession.getAttribute(AuthController.ATRIBUTO_SESION)).isEqualTo(sesionNuevo);
    assertThat(resSession.getAttribute(AuthController.ATRIBUTO_REGISTRO)).isNull();
  }

  @Test
  @DisplayName("H-04: Acceso anonimo a /admin/camiones redirige a /login y muestra advertencia una vez")
  void accesoAnonimoMuestraAdvertenciaUnaSolaVez() throws Exception {
    MvcResult redir = mockMvc.perform(get("/admin/camiones"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"))
        .andReturn();

    MockHttpSession session = (MockHttpSession) redir.getRequest().getSession(false);
    assertThat(session).isNotNull();

    mockMvc.perform(get("/login").session(session))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString(AuthController.MENSAJE_REQUIERE_LOGIN)));

    mockMvc.perform(get("/login").session(session))
        .andExpect(status().isOk())
        .andExpect(content().string(not(containsString(AuthController.MENSAJE_REQUIERE_LOGIN))));
  }

  @Test
  @DisplayName("H-04: GET /login?error=oauth2 muestra mensaje de error amigable")
  void errorOauth2EnLoginMuestraBanner() throws Exception {
    mockMvc.perform(get("/login").param("error", "oauth2"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString(
            "No pudimos completar el inicio de sesión externo. Intentá nuevamente.")));
  }

  @Test
  @DisplayName("H-04: SesionExpiradaException invalida sesion y redirige a /login con advertencia")
  void sesionExpiradaInvalidaSesionYRedirigeConAdvertencia() throws Exception {
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(
        AuthController.ATRIBUTO_SESION,
        new SesionUsuario(1L, "admin", "ADMIN", "jwt-expirado"));
    when(donanteService.obtenerDontantes(any()))
        .thenThrow(new SesionExpiradaException(AuthController.MENSAJE_SESION_EXPIRADA));

    MvcResult res = mockMvc.perform(get("/donantes").session(session))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"))
        .andReturn();

    MockHttpSession nuevaSesion = (MockHttpSession) res.getRequest().getSession(false);
    assertThat(nuevaSesion).isNotNull();
    assertThat(nuevaSesion.getAttribute(AuthController.ATRIBUTO_SESION)).isNull();

    mockMvc.perform(get("/login").session(nuevaSesion))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString(AuthController.MENSAJE_SESION_EXPIRADA)));
  }

  @Test
  @DisplayName("H-04: RestClientConfig distingue 401 de /api/auth/* vs sesion expirada")
  void restClientDiferencia401AuthYSesionExpirada() throws Exception {
    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/", exchange -> {
      exchange.sendResponseHeaders(401, -1);
      exchange.close();
    });
    server.start();
    try {
      String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
      RestClient client = new RestClientConfig().restClient(baseUrl);

      assertThrows(
          SesionExpiradaException.class,
          () -> client.get()
              .uri("/api/donantes/me")
              .header(HttpHeaders.AUTHORIZATION, "Bearer expired-token")
              .retrieve()
              .toBodilessEntity());

      assertThrows(
          HttpClientErrorException.Unauthorized.class,
          () -> client.post()
              .uri("/api/auth/login")
              .retrieve()
              .toBodilessEntity());
    } finally {
      server.stop(0);
    }
  }
}
