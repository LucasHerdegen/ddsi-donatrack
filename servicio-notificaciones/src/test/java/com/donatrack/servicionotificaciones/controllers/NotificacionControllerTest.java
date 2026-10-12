package com.donatrack.servicionotificaciones.controllers;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionDto;
import com.donatrack.servicionotificaciones.service.impl.NotificacionServicieImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

@WebMvcTest(NotificacionController.class)
public class NotificacionControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private NotificacionServicieImpl notificacionService;

  @Test
  @DisplayName("POST /api/notificaciones/{id} devuelve las notificaciones del donante")
  void postVerNotificaciones() throws Exception {
    NotificacionDto dto = new NotificacionDto(
        "EMAIL",
        LocalDateTime.of(2026, 10, 12, 20, 50, 15),
        "Tu donación ha sido recibida",
        "Donación Confirmada"
    );

    when(notificacionService.enviarNotificaciones(1L)).thenReturn(List.of(dto));

    mockMvc.perform(post("/api/notificaciones/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].tituloMensaje").value("Donación Confirmada"))
        .andExpect(jsonPath("$[0].contenido").value("Tu donación ha sido recibida"))
        .andExpect(jsonPath("$[0].medio").value("EMAIL"));

    verify(notificacionService).enviarNotificaciones(1L);
  }

  @Test
  @DisplayName("GET /api/notificaciones/{id} devuelve las notificaciones del donante")
  void getVerNotificaciones() throws Exception {
    NotificacionDto dto = new NotificacionDto(
        "EMAIL",
        LocalDateTime.of(2026, 10, 12, 20, 50, 15),
        "Tu donación ha sido recibida",
        "Donación Confirmada"
    );

    when(notificacionService.enviarNotificaciones(1L)).thenReturn(List.of(dto));

    mockMvc.perform(get("/api/notificaciones/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].tituloMensaje").value("Donación Confirmada"))
        .andExpect(jsonPath("$[0].contenido").value("Tu donación ha sido recibida"))
        .andExpect(jsonPath("$[0].medio").value("EMAIL"));

    verify(notificacionService).enviarNotificaciones(1L);
  }
}
