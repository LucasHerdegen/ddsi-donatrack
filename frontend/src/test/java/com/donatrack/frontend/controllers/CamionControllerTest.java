package com.donatrack.frontend.controllers;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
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
}
