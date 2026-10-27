package com.donatrack.frontend.controllers;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.DemasiadasSolicitudesException;
import com.donatrack.frontend.services.AutenticacionService;
import com.donatrack.frontend.services.DonanteService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AuthRateLimitControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private AutenticacionService autenticacionService;

  @MockitoBean
  private DonanteService donanteService;

  @Test
  @DisplayName("Happy Path: POST /login exitoso redirige a /home")
  void loginExitosoRedirigeAHome() throws Exception {
    SesionUsuario sesion = new SesionUsuario(1L, "juan", "DONANTE", "jwt-token");
    when(this.autenticacionService.login("juan", "secreto123")).thenReturn(sesion);

    this.mockMvc.perform(post("/login")
            .param("identificador", "juan")
            .param("password", "secreto123"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/home"));
  }

  @Test
  @DisplayName("Failing Path: POST /login bloqueado por Rate Limit muestra mensaje amigable")
  void loginBloqueadoPorRateLimitMuestraMensajeAmigable() throws Exception {
    String mensajeCooldown =
        "Superaste el límite de 10 intentos fallidos. Debés esperar 1 minuto antes de reintentar.";
    when(this.autenticacionService.login(anyString(), anyString()))
        .thenThrow(new DemasiadasSolicitudesException(mensajeCooldown, 60L));

    this.mockMvc.perform(post("/login")
            .param("identificador", "juan")
            .param("password", "claveErronea"))
        .andExpect(status().isOk())
        .andExpect(view().name("auth/login"))
        .andExpect(model().attribute("error", mensajeCooldown))
        .andExpect(content().string(containsString("1 minuto")));
  }

  @Test
  @DisplayName("Failing Path: POST /registro bloqueado por Rate Limit muestra mensaje amigable")
  void registroBloqueadoPorRateLimitMuestraMensajeAmigable() throws Exception {
    String mensajeCooldown =
        "Demasiados intentos fallidos de autenticación. Debés esperar 10 minutos.";
    when(this.autenticacionService.registrar(anyString(), anyString(), anyString(), anyString()))
        .thenThrow(new DemasiadasSolicitudesException(mensajeCooldown, 600L));

    this.mockMvc.perform(post("/registro")
            .param("username", "nuevoUsuario")
            .param("email", "nuevo@ejemplo.com")
            .param("password", "Password123!")
            .param("confirmacionPassword", "Password123!")
            .param("tipoCuenta", "PERSONA_DONANTE"))
        .andExpect(status().isOk())
        .andExpect(view().name("auth/registro-cuenta"))
        .andExpect(model().attribute("error", mensajeCooldown));
  }

  @Test
  @DisplayName("Failing Path: Ruta general que recibe HTTP 429 renderiza vista amigable error/429")
  void rutaGeneralConDemasiadasSolicitudesRenderizaVista429() throws Exception {
    MockHttpSession adminSession = new MockHttpSession();
    adminSession.setAttribute(
        AuthController.ATRIBUTO_SESION,
        new SesionUsuario(1L, "admin", "ADMIN", "token-admin"));

    String mensaje =
        "Superaste el límite de 100 solicitudes por minuto. Debés esperar 10 minutos.";
    when(this.donanteService.obtenerDontantes(any()))
        .thenThrow(new DemasiadasSolicitudesException(mensaje, 600L));

    this.mockMvc.perform(get("/donantes").session(adminSession))
        .andExpect(status().isTooManyRequests())
        .andExpect(view().name("error/429"))
        .andExpect(model().attribute("message", mensaje))
        .andExpect(model().attribute("segundosEspera", 600L))
        .andExpect(content().string(containsString("Demasiadas solicitudes")));
  }
}
