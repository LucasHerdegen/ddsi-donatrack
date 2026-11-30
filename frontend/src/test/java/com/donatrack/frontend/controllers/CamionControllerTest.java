package com.donatrack.frontend.controllers;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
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
import com.donatrack.frontend.services.CamionesService;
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
class CamionControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private CamionesService camionesService;

  private SesionUsuario sesionAdmin() {
    return new SesionUsuario(1L, "admin", "ADMIN", "fake-admin-jwt");
  }

  private SesionUsuario sesionDonante() {
    return new SesionUsuario(2L, "donante", "DONANTE", "fake-donante-jwt");
  }

  @Test
  @DisplayName("Happy Path: POST /camiones/planificaciones con rol ADMIN solicita asignación")
  void planificarRutas_ConRolAdmin_RedirigeConMensajeExito() throws Exception {
    doNothing().when(camionesService).planificarRutas();

    mockMvc.perform(post("/camiones/planificaciones")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/camiones"))
        .andExpect(flash().attribute(
            "mensajeExito",
            "La solicitud de asignación de rutas fue aceptada "
                + "y se está procesando en segundo plano."));

    verify(camionesService).planificarRutas();
  }

  @Test
  @DisplayName("Resiliencia: GET /camiones con logística caída muestra errorServicio sin 500")
  void obtenerCamionesConServicioCaidoMuestraAlerta() throws Exception {
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(
            AuthController.ATRIBUTO_SESION,
            new SesionUsuario(1L, "admin", "ADMIN", "fake-jwt"));

    when(camionesService.obtenerCamiones(any()))
        .thenThrow(new BackendNoDisponibleException("Logística caída"));

    mockMvc.perform(get("/camiones").session(session))
        .andExpect(status().isOk())
        .andExpect(view().name("camiones/camiones"))
        .andExpect(model().attributeExists("errorServicio"))
        .andExpect(content().string(containsString("Gestión de Camiones")))
        .andExpect(content().string(containsString("No hay camiones")));
  }

  @Test
  @DisplayName("Failing Path: POST /camiones/planificaciones con rol DONANTE redirige a /forbidden")
  void planificarRutas_ConRolDonante_RedirigeForbidden() throws Exception {
    mockMvc.perform(post("/camiones/planificaciones")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionDonante()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/forbidden"));

    verify(camionesService, never()).planificarRutas();
  }

  @Test
  @DisplayName("Failing Path: POST /camiones/planificaciones sin sesión redirige a /login")
  void planificarRutas_SinSesion_RedirigeLogin() throws Exception {
    mockMvc.perform(post("/camiones/planificaciones"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"));

    verify(camionesService, never()).planificarRutas();
  }

  @Test
  @DisplayName("Failing Path: POST /camiones/planificaciones con error setea mensajeError")
  void planificarRutas_ConErrorDeServicio_RedirigeConMensajeError() throws Exception {
    doThrow(new RuntimeException("Conexión rechazada")).when(camionesService).planificarRutas();

    mockMvc.perform(post("/camiones/planificaciones")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/camiones"))
        .andExpect(flash().attributeExists("mensajeError"));

    verify(camionesService).planificarRutas();
  }
}
