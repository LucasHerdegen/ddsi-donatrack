package com.donatrack.frontend.controllers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.exceptions.CambioPasswordInvalidoException;
import com.donatrack.frontend.exceptions.CredencialesInvalidasException;
import com.donatrack.frontend.exceptions.DemasiadasSolicitudesException;
import com.donatrack.frontend.services.AutenticacionService;
import com.donatrack.frontend.services.NotificacionesService;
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
class CambiarPasswordControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private AutenticacionService autenticacionService;

  @MockitoBean
  private NotificacionesService notificacionesService;

  private MockHttpSession crearSesionDonante() {
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(
        AuthController.ATRIBUTO_SESION,
        new SesionUsuario(10L, "donante.csv@mail.com", "DONANTE", "jwt-viejo"));
    return session;
  }

  @Test
  @DisplayName("Happy Path: GET /cambiar-password autenticado renderiza formulario")
  void getCambiarPasswordAutenticadoRenderizaFormulario() throws Exception {
    when(this.notificacionesService.tieneNotificacionesSinLeer(10L)).thenReturn(false);

    this.mockMvc.perform(get("/cambiar-password").session(crearSesionDonante()))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(model().attribute("contenido", "auth/cambiar-password"))
        .andExpect(content().string(containsString("Cambiar contraseña")))
        .andExpect(content().string(containsString("Guardar nueva contraseña")));
  }

  @Test
  @DisplayName("Happy Path: POST /cambiar-password actualiza JWT en sesion y redirige con exito")
  void postCambiarPasswordExitosoActualizaSesionYRedirigeConMensaje() throws Exception {
    MockHttpSession session = crearSesionDonante();
    SesionUsuario sesionRenovada =
        new SesionUsuario(10L, "donante.csv@mail.com", "DONANTE", "jwt-nuevo");

    when(this.autenticacionService.cambiarPassword("tempCsv1", "MiNuevaClave2026"))
        .thenReturn(sesionRenovada);

    this.mockMvc.perform(post("/cambiar-password")
            .session(session)
            .param("passwordActual", "tempCsv1")
            .param("nuevaPassword", "MiNuevaClave2026")
            .param("confirmacionPassword", "MiNuevaClave2026"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/cambiar-password"))
        .andExpect(flash().attributeExists("mensajeExito"));

    assertThat(session.getAttribute(AuthController.ATRIBUTO_SESION)).isEqualTo(sesionRenovada);
    verify(this.autenticacionService).cambiarPassword("tempCsv1", "MiNuevaClave2026");
  }

  @Test
  @DisplayName("Failing Path: GET /cambiar-password sin sesion redirige a /login")
  void getCambiarPasswordSinSesionRedirigeALogin() throws Exception {
    this.mockMvc.perform(get("/cambiar-password"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"));
  }

  @Test
  @DisplayName("Failing Path: POST /cambiar-password sin sesion redirige a /login")
  void postCambiarPasswordSinSesionRedirigeALogin() throws Exception {
    this.mockMvc.perform(post("/cambiar-password")
            .param("passwordActual", "tempCsv1")
            .param("nuevaPassword", "MiNuevaClave2026")
            .param("confirmacionPassword", "MiNuevaClave2026"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"));

    verify(this.autenticacionService, never()).cambiarPassword(anyString(), anyString());
  }

  @Test
  @DisplayName("Failing Path: POST /cambiar-password con confirmacion distinta muestra error")
  void postCambiarPasswordConConfirmacionDistintaMuestraErrorValidacion() throws Exception {
    when(this.notificacionesService.tieneNotificacionesSinLeer(10L)).thenReturn(false);

    this.mockMvc.perform(post("/cambiar-password")
            .session(crearSesionDonante())
            .param("passwordActual", "tempCsv1")
            .param("nuevaPassword", "MiNuevaClave2026")
            .param("confirmacionPassword", "OtraClave2026"))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(model().attributeHasFieldErrors("cambiarPasswordForm", "confirmacionPassword"))
        .andExpect(content().string(containsString("Las contraseñas no coinciden")));

    verify(this.autenticacionService, never()).cambiarPassword(anyString(), anyString());
  }

  @Test
  @DisplayName("Failing Path: POST /cambiar-password con nueva igual a la actual muestra error")
  void postCambiarPasswordConNuevaIgualALaActualMuestraErrorValidacion() throws Exception {
    when(this.notificacionesService.tieneNotificacionesSinLeer(10L)).thenReturn(false);

    this.mockMvc.perform(post("/cambiar-password")
            .session(crearSesionDonante())
            .param("passwordActual", "MismaClave123")
            .param("nuevaPassword", "MismaClave123")
            .param("confirmacionPassword", "MismaClave123"))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(model().attributeHasFieldErrors("cambiarPasswordForm", "nuevaPassword"))
        .andExpect(content().string(containsString("distinta a la actual")));

    verify(this.autenticacionService, never()).cambiarPassword(anyString(), anyString());
  }

  @Test
  @DisplayName("Failing Path: POST /cambiar-password rechazado por backend 400 muestra detalle")
  void postCambiarPasswordConClaveActualIncorrectaMuestraErrorBackend() throws Exception {
    when(this.notificacionesService.tieneNotificacionesSinLeer(10L)).thenReturn(false);
    when(this.autenticacionService.cambiarPassword("incorrecta", "MiNuevaClave2026"))
        .thenThrow(new CambioPasswordInvalidoException("La contraseña actual es incorrecta"));

    this.mockMvc.perform(post("/cambiar-password")
            .session(crearSesionDonante())
            .param("passwordActual", "incorrecta")
            .param("nuevaPassword", "MiNuevaClave2026")
            .param("confirmacionPassword", "MiNuevaClave2026"))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(model().attribute("error", "La contraseña actual es incorrecta"))
        .andExpect(content().string(containsString("La contraseña actual es incorrecta")));
  }

  @Test
  @DisplayName("Failing Path: POST /cambiar-password con sesion expirada redirige a /login")
  void postCambiarPasswordConSesionExpiradaInvalidaSesionYRedirigeALogin() throws Exception {
    MockHttpSession session = crearSesionDonante();
    when(this.autenticacionService.cambiarPassword("tempCsv1", "MiNuevaClave2026"))
        .thenThrow(new CredencialesInvalidasException(
            "Tu sesión expiró. Iniciá sesión nuevamente."));

    this.mockMvc.perform(post("/cambiar-password")
            .session(session)
            .param("passwordActual", "tempCsv1")
            .param("nuevaPassword", "MiNuevaClave2026")
            .param("confirmacionPassword", "MiNuevaClave2026"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"))
        .andExpect(flash().attribute("error", "Tu sesión expiró. Iniciá sesión nuevamente."));

    assertThat(session.isInvalid()).isTrue();
  }

  @Test
  @DisplayName("Failing Path: POST /cambiar-password con servicio caido degrada sin 500")
  void postCambiarPasswordConServicioCaidoMuestraMensajeDegradado() throws Exception {
    when(this.notificacionesService.tieneNotificacionesSinLeer(10L)).thenReturn(false);
    when(this.autenticacionService.cambiarPassword("tempCsv1", "MiNuevaClave2026"))
        .thenThrow(new BackendNoDisponibleException("Servicio caido"));

    this.mockMvc.perform(post("/cambiar-password")
            .session(crearSesionDonante())
            .param("passwordActual", "tempCsv1")
            .param("nuevaPassword", "MiNuevaClave2026")
            .param("confirmacionPassword", "MiNuevaClave2026"))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(model().attributeExists("error"))
        .andExpect(content().string(
            containsString("servicio de autenticación no está disponible")));
  }

  @Test
  @DisplayName("Failing Path: POST /cambiar-password bloqueado por Rate Limit muestra cooldown")
  void postCambiarPasswordBloqueadoPorRateLimitMuestraMensajeAmigable() throws Exception {
    when(this.notificacionesService.tieneNotificacionesSinLeer(10L)).thenReturn(false);
    String mensaje = "Superaste el límite de intentos. Esperá 1 minuto.";
    when(this.autenticacionService.cambiarPassword("tempCsv1", "MiNuevaClave2026"))
        .thenThrow(new DemasiadasSolicitudesException(mensaje, 60L));

    this.mockMvc.perform(post("/cambiar-password")
            .session(crearSesionDonante())
            .param("passwordActual", "tempCsv1")
            .param("nuevaPassword", "MiNuevaClave2026")
            .param("confirmacionPassword", "MiNuevaClave2026"))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(model().attribute("error", mensaje))
        .andExpect(content().string(containsString("1 minuto")));
  }
}
