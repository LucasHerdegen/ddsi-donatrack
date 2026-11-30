package com.donatrack.frontend.controllers;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.donatrack.frontend.dto.vistas.NotificacionDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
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
        .andExpect(model().attribute("sinLeerCount", 15L))
        .andExpect(model().attribute("tieneNotificacionesSinLeer", true))
        .andExpect(model().attribute("limite", 10))
        .andExpect(model().attribute("notificaciones", listaCompleta.subList(0, 10)))
        .andExpect(content().string(containsString("Marcar todas como leídas")))
        .andExpect(content().string(containsString("Marcar como leída")))
        .andExpect(content().string(containsString("bg-accent ring-2 ring-white")));

    verify(notificacionesService).obtenerNotificaciones(3L);
  }

  @Test
  @DisplayName("Happy Path: Donante con todas las notificaciones leídas ve estilo grisáceo y campanita sin punto rojo")
  void verNotificacionesTodasLeidasSinPuntoRojo() throws Exception {
    SesionUsuario sesion = new SesionUsuario(3L, "laura.gomez", "DONANTE", "fake-token");
    List<NotificacionDto> leidas = List.of(
        new NotificacionDto(1L, "Aviso Leído", "Contenido ya leído", "Ayer", true, "INFO")
    );

    when(notificacionesService.obtenerNotificaciones(3L)).thenReturn(leidas);

    mockMvc.perform(get("/notificaciones").sessionAttr(AuthController.ATRIBUTO_SESION, sesion))
        .andExpect(status().isOk())
        .andExpect(model().attribute("sinLeerCount", 0L))
        .andExpect(model().attribute("tieneNotificacionesSinLeer", false))
        .andExpect(content().string(containsString("bg-slate-100/90")))
        .andExpect(content().string(containsString("Todas leídas")))
        .andExpect(content().string(not(containsString("bg-accent ring-2 ring-white"))));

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
  @DisplayName("Happy Path: POST /notificaciones/{id}/leer marca la notificación como leída y redirige conservando el límite")
  void marcarComoLeidaExitoso() throws Exception {
    SesionUsuario sesion = new SesionUsuario(3L, "laura.gomez", "DONANTE", "fake-token");

    mockMvc.perform(post("/notificaciones/22/leer")
            .param("limite", "20")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesion))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/notificaciones?limite=20"));

    verify(notificacionesService).marcarComoLeida(22L);
  }

  @Test
  @DisplayName("Happy Path: POST /notificaciones/leer-todas marca todas las notificaciones del donante como leídas")
  void marcarTodasComoLeidasExitoso() throws Exception {
    SesionUsuario sesion = new SesionUsuario(3L, "laura.gomez", "DONANTE", "fake-token");

    mockMvc.perform(post("/notificaciones/leer-todas")
            .param("limite", "10")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesion))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/notificaciones?limite=10"));

    verify(notificacionesService).marcarTodasComoLeidas(3L);
  }

  @Test
  @DisplayName("Security Path: POST /notificaciones/{id}/leer sin sesión redirige a /login")
  void marcarComoLeidaAnonimoRedirigeALogin() throws Exception {
    mockMvc.perform(post("/notificaciones/22/leer"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"));

    verifyNoInteractions(notificacionesService);
  }

  @Test
  @DisplayName("Happy Path: POST /notificaciones/leer-todas con rol ADMIN marca notificaciones")
  void marcarTodasComoLeidasAdminExitoso() throws Exception {
    SesionUsuario sesionAdmin = new SesionUsuario(1L, "admin", "ADMIN", "token");

    mockMvc.perform(post("/notificaciones/leer-todas")
            .param("limite", "10")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/notificaciones?limite=10"))
        .andExpect(flash().attributeExists("mensajeExito"));

    verify(notificacionesService).marcarTodasComoLeidas(1L);
  }

  @Test
  @DisplayName("Security Path: POST /notificaciones/leer-todas con rol CHOFER redirige a /forbidden")
  void marcarTodasComoLeidasChoferRedirigeAForbidden() throws Exception {
    SesionUsuario sesionChofer = new SesionUsuario(21L, "carlos.chofer", "CHOFER", "token");

    mockMvc.perform(post("/notificaciones/leer-todas")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionChofer))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/forbidden"));

    verifyNoInteractions(notificacionesService);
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
  @DisplayName("Happy Path: Usuario con rol ADMIN accede a su centro de notificaciones")
  void verNotificacionesRolAdminExitoso() throws Exception {
    SesionUsuario sesionAdmin = new SesionUsuario(1L, "admin", "ADMIN", "token");
    List<NotificacionDto> listaAdmin = List.of(
        new NotificacionDto(
            50L,
            "Problema con la entrega",
            "Incidente en entrega #13",
            "24/11/2026 12:30",
            false,
            "INFO"));
    when(notificacionesService.obtenerNotificaciones(1L)).thenReturn(listaAdmin);

    mockMvc.perform(get("/notificaciones")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(content().string(containsString("Problema con la entrega")))
        .andExpect(content().string(containsString("Incidente en entrega #13")));

    verify(notificacionesService).obtenerNotificaciones(1L);
  }

  @Test
  @DisplayName("Security Path: Usuario con rol CHOFER es redirigido a /forbidden en /notificaciones")
  void accesoRolChoferRedirigeAForbidden() throws Exception {
    SesionUsuario sesionChofer = new SesionUsuario(21L, "carlos.chofer", "CHOFER", "token");

    mockMvc.perform(get("/notificaciones")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionChofer))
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

  @Test
  @DisplayName("Happy Path: Notificación de insignia con URL de Mastodon se renderiza con link clickeable y saltos de línea")
  void verNotificacionConEnlaceMastodonRenderizaLink() throws Exception {
    SesionUsuario sesion = new SesionUsuario(7L, "valentina.garcia", "DONANTE", "fake-token");
    String url = "https://mastodon.social/@DonanteAnonimo/117669048751901049";
    NotificacionDto noti = new NotificacionDto(
        38L,
        "Nueva insignia",
        "Felicidades conseguiste una nueva insignia: Hábil Donador\nMirá tu publicación en Mastodon: "
            + url,
        "Hoy",
        false,
        "MISION");

    when(notificacionesService.obtenerNotificaciones(7L)).thenReturn(List.of(noti));

    mockMvc.perform(get("/notificaciones").sessionAttr(AuthController.ATRIBUTO_SESION, sesion))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("whitespace-pre-line")))
        .andExpect(content().string(containsString("href=\"" + url + "\"")))
        .andExpect(content().string(containsString("Ver publicación en Mastodon")));
  }

  @Test
  @DisplayName("Degradación (H-01): servicio caído muestra advertencia y oculta estado vacío falso")
  void verNotificacionesConServicioCaidoMuestraAlertaDegradadaYOcultaEstadoVacio()
      throws Exception {
    SesionUsuario sesion = new SesionUsuario(5L, "sofia.lopez", "DONANTE", "fake-token");
    when(notificacionesService.obtenerNotificaciones(5L))
        .thenThrow(new BackendNoDisponibleException("servicio-notificaciones caído"));

    mockMvc.perform(get("/notificaciones").sessionAttr(AuthController.ATRIBUTO_SESION, sesion))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(model().attribute("servicioNoDisponible", true))
        .andExpect(model().attributeExists("errorServicio"))
        .andExpect(content().string(containsString(
            "El servicio de notificaciones no está disponible temporalmente")))
        .andExpect(content().string(containsString("Reintentar")))
        .andExpect(content().string(not(containsString("No hay notificaciones para mostrar"))));

    verify(notificacionesService).obtenerNotificaciones(5L);
  }
}
