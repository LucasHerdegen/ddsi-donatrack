package com.donatrack.frontend.controllers;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.donatrack.frontend.dto.vistas.NotificacionDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.services.NotificacionesService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

@SpringBootTest
@AutoConfigureMockMvc
public class NotificacionesControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private NotificacionesService notificacionesService;

  @Test
  @DisplayName("GET /notificaciones/{id} consulta las notificaciones del donante por path variable")
  void verNotificacionesPorPathVariable() throws Exception {
    NotificacionDto noti = new NotificacionDto(
        null,
        "Asignación Confirmada",
        "Se ha asignado un camión para tu donación",
        "12/10/2026 15:30",
        false,
        "INFO"
    );

    when(notificacionesService.obtenerNotificaciones(10L)).thenReturn(List.of(noti));

    mockMvc.perform(get("/notificaciones/10"))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(model().attributeExists("notificaciones"))
        .andExpect(model().attribute("donanteId", 10L))
        .andExpect(model().attribute("notificaciones", List.of(noti)));

    verify(notificacionesService).obtenerNotificaciones(10L);
  }

  @Test
  @DisplayName("GET /notificaciones?id=5 consulta las notificaciones por parámetro de query")
  void verNotificacionesPorParametroQuery() throws Exception {
    NotificacionDto noti = new NotificacionDto(
        null,
        "Misión cumplida",
        "Has completado la misión de donaciones",
        "12/10/2026 18:00",
        false,
        "INFO"
    );

    when(notificacionesService.obtenerNotificaciones(5L)).thenReturn(List.of(noti));

    mockMvc.perform(get("/notificaciones").param("id", "5"))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(model().attribute("donanteId", 5L))
        .andExpect(model().attribute("notificaciones", List.of(noti)));

    verify(notificacionesService).obtenerNotificaciones(5L);
  }

  @Test
  @DisplayName("GET /notificaciones toma el id del donante desde la sesión de usuario")
  void verNotificacionesDesdeSesion() throws Exception {
    SesionUsuario sesion = new SesionUsuario(7L, "donante1", "DONANTE", "fake-token");
    NotificacionDto noti = new NotificacionDto(
        null,
        "Bienvenido",
        "Gracias por registrarte como donante",
        "",
        false,
        "INFO"
    );

    when(notificacionesService.obtenerNotificaciones(7L)).thenReturn(List.of(noti));

    mockMvc.perform(get("/notificaciones").sessionAttr(AuthController.ATRIBUTO_SESION, sesion))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(model().attribute("donanteId", 7L))
        .andExpect(model().attribute("notificaciones", List.of(noti)));

    verify(notificacionesService).obtenerNotificaciones(7L);
  }
}
