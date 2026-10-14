package com.donatrack.frontend.controllers;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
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

import java.util.ArrayList;
import java.util.List;

@SpringBootTest
@AutoConfigureMockMvc
public class NotificacionesControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private NotificacionesService notificacionesService;

  @Test
  @DisplayName("Happy Path: Donante autenticado consulta sus notificaciones con límite por defecto")
  void verNotificacionesDonanteAutenticadoConLimitePorDefecto() throws Exception {
    SesionUsuario sesion = new SesionUsuario(3L, "laura.gomez", "DONANTE", "fake-token");
    List<NotificacionDto> listaCompleta = new ArrayList<>();
    for (int i = 1; i <= 15; i++) {
      listaCompleta.add(new NotificacionDto((long) i, "Aviso " + i, "Contenido " + i, "Hoy", false, "INFO"));
    }

    when(notificacionesService.obtenerNotificaciones(3L)).thenReturn(listaCompleta);

    mockMvc.perform(get("/notificaciones").sessionAttr(AuthController.ATRIBUTO_SESION, sesion))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(model().attribute("donanteId", 3L))
        .andExpect(model().attribute("totalNotificaciones", 15))
        .andExpect(model().attribute("limite", 10))
        .andExpect(model().attribute("notificaciones", listaCompleta.subList(0, 10)));

    verify(notificacionesService).obtenerNotificaciones(3L);
  }

  @Test
  @DisplayName("Happy Path: Donante autenticado con límite personalizado")
  void verNotificacionesDonanteConLimitePersonalizado() throws Exception {
    SesionUsuario sesion = new SesionUsuario(3L, "laura.gomez", "DONANTE", "fake-token");
    List<NotificacionDto> listaCompleta = new ArrayList<>();
    for (int i = 1; i <= 12; i++) {
      listaCompleta.add(new NotificacionDto((long) i, "Aviso " + i, "Contenido " + i, "Hoy", false, "INFO"));
    }

    when(notificacionesService.obtenerNotificaciones(3L)).thenReturn(listaCompleta);

    mockMvc.perform(get("/notificaciones")
            .param("limite", "5")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesion))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(model().attribute("donanteId", 3L))
        .andExpect(model().attribute("totalNotificaciones", 12))
        .andExpect(model().attribute("limite", 5))
        .andExpect(model().attribute("notificaciones", listaCompleta.subList(0, 5)));

    verify(notificacionesService).obtenerNotificaciones(3L);
  }

  @Test
  @DisplayName("Happy Path: Donante autenticado con limite=-1 ve todas las notificaciones")
  void verTodasLasNotificacionesConLimiteNegativo() throws Exception {
    SesionUsuario sesion = new SesionUsuario(3L, "laura.gomez", "DONANTE", "fake-token");
    List<NotificacionDto> listaCompleta = new ArrayList<>();
    for (int i = 1; i <= 12; i++) {
      listaCompleta.add(new NotificacionDto((long) i, "Aviso " + i, "Contenido " + i, "Hoy", false, "INFO"));
    }

    when(notificacionesService.obtenerNotificaciones(3L)).thenReturn(listaCompleta);

    mockMvc.perform(get("/notificaciones")
            .param("limite", "-1")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesion))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(model().attribute("donanteId", 3L))
        .andExpect(model().attribute("totalNotificaciones", 12))
        .andExpect(model().attribute("limite", -1))
        .andExpect(model().attribute("notificaciones", listaCompleta));

    verify(notificacionesService).obtenerNotificaciones(3L);
  }

  @Test
  @DisplayName("Security Path: Usuario no autenticado es redirigido a /login")
  void accesoAnonimoRedirigeALogin() throws Exception {
    mockMvc.perform(get("/notificaciones"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"));

    verifyNoInteractions(notificacionesService);
  }

  @Test
  @DisplayName("Security Path: Usuario con rol ADMIN es redirigido a /forbidden")
  void accesoRolAdminRedirigeAForbidden() throws Exception {
    SesionUsuario sesionAdmin = new SesionUsuario(1L, "admin", "ADMIN", "token");

    mockMvc.perform(get("/notificaciones").sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/forbidden"));

    verifyNoInteractions(notificacionesService);
  }

  @Test
  @DisplayName("Security Path: Usuario con rol ENTIDAD_BENEFICIARIA es redirigido a /forbidden")
  void accesoRolEntidadRedirigeAForbidden() throws Exception {
    SesionUsuario sesionEntidad = new SesionUsuario(17L, "comedor", "ENTIDAD_BENEFICIARIA", "token");

    mockMvc.perform(get("/notificaciones").sessionAttr(AuthController.ATRIBUTO_SESION, sesionEntidad))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/forbidden"));

    verifyNoInteractions(notificacionesService);
  }

  @Test
  @DisplayName("Edge Path: Donante sin notificaciones muestra lista vacía")
  void verNotificacionesDonanteSinNotificaciones() throws Exception {
    SesionUsuario sesion = new SesionUsuario(99L, "nuevo.donante", "DONANTE", "token");
    when(notificacionesService.obtenerNotificaciones(99L)).thenReturn(List.of());

    mockMvc.perform(get("/notificaciones").sessionAttr(AuthController.ATRIBUTO_SESION, sesion))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(model().attribute("donanteId", 99L))
        .andExpect(model().attribute("totalNotificaciones", 0))
        .andExpect(model().attribute("notificaciones", List.of()));

    verify(notificacionesService).obtenerNotificaciones(99L);
  }
}
