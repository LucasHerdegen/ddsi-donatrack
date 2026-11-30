package com.donatrack.frontend.controllers;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.services.EntidadesService;
import com.donatrack.frontend.services.NotificacionesService;
import java.util.List;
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
public class NavbarTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private EntidadesService entidadesService;

  @MockitoBean
  private NotificacionesService notificacionesService;

  @Test
  @DisplayName("Happy Path: Rol DONANTE sin notificaciones pendientes renderiza campanita limpia sin punto rojo")
  void navbarRolDonanteRenderizaAccesosYCampanaSinPuntoRojo() throws Exception {
    when(entidadesService.obtenerEntidades(any())).thenReturn(List.of());
    when(notificacionesService.tieneNotificacionesSinLeer(10L)).thenReturn(false);

    MockHttpSession session = new MockHttpSession();
    session.setAttribute(AuthController.ATRIBUTO_SESION, new SesionUsuario(10L, "donante1", "DONANTE", "token"));

    mockMvc.perform(get("/busqueda-entidades").session(session))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("/mis-donaciones")))
        .andExpect(content().string(containsString("/mis-incentivos")))
        .andExpect(content().string(containsString("/busqueda-entidades")))
        .andExpect(content().string(containsString("href=\"/notificaciones\"")))
        .andExpect(content().string(containsString("href=\"/cambiar-password\"")))
        .andExpect(content().string(not(containsString("bg-accent ring-2 ring-white"))))
        .andExpect(content().string(not(containsString("/disponibles"))));
  }

  @Test
  @DisplayName("Happy Path: Rol DONANTE con notificaciones sin leer renderiza campanita con puntito rojo")
  void navbarRolDonanteConNotificacionesSinLeerMuestraPuntoRojo() throws Exception {
    when(entidadesService.obtenerEntidades(any())).thenReturn(List.of());
    when(notificacionesService.tieneNotificacionesSinLeer(10L)).thenReturn(true);

    MockHttpSession session = new MockHttpSession();
    session.setAttribute(AuthController.ATRIBUTO_SESION, new SesionUsuario(10L, "donante1", "DONANTE", "token"));

    mockMvc.perform(get("/busqueda-entidades").session(session))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("href=\"/notificaciones\"")))
        .andExpect(content().string(containsString("bg-accent ring-2 ring-white")));
  }

  @Test
  @DisplayName("Happy Path: Rol ADMIN renderiza enlaces de administrador y campana de notificaciones")
  void navbarRolAdminRenderizaAccesosAdminYCampana() throws Exception {
    when(entidadesService.obtenerEntidades(any())).thenReturn(List.of());
    when(notificacionesService.tieneNotificacionesSinLeer(1L)).thenReturn(true);

    MockHttpSession session = new MockHttpSession();
    session.setAttribute(AuthController.ATRIBUTO_SESION, new SesionUsuario(1L, "adminUser", "ADMIN", "token"));

    mockMvc.perform(get("/busqueda-entidades").session(session))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("/registro")))
        .andExpect(content().string(containsString("/donantes")))
        .andExpect(content().string(containsString("/rankings")))
        .andExpect(content().string(containsString("/disponibles")))
        .andExpect(content().string(containsString("href=\"/notificaciones\"")))
        .andExpect(content().string(containsString("bg-accent ring-2 ring-white")))
        .andExpect(content().string(not(containsString("/mis-donaciones"))));
  }

  @Test
  @DisplayName("Happy Path: Rol ENTIDAD_BENEFICIARIA renderiza enlaces, campana y punto rojo en /home")
  void navbarRolEntidadBeneficiariaRenderizaAccesosYCampanaConPuntoRojo() throws Exception {
    when(entidadesService.obtenerEntidades(any())).thenReturn(List.of());
    when(notificacionesService.tieneNotificacionesSinLeer(42L)).thenReturn(true);

    MockHttpSession session = new MockHttpSession();
    session.setAttribute(AuthController.ATRIBUTO_SESION, new SesionUsuario(42L, "comedorSanCayetano", "ENTIDAD_BENEFICIARIA", "token"));

    mockMvc.perform(get("/busqueda-entidades").session(session))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("/entidad/donacionesAsignadas")))
        .andExpect(content().string(containsString("/entidad/mapaDonaciones")))
        .andExpect(content().string(containsString("/entidad/necesidades")))
        .andExpect(content().string(containsString("href=\"/entidad/notificaciones\"")))
        .andExpect(content().string(containsString("bg-accent ring-2 ring-white")))
        .andExpect(content().string(not(containsString("/mis-donaciones"))))
        .andExpect(content().string(not(containsString("href=\"/notificaciones\""))));
  }

  @Test
  @DisplayName("Happy Path: Rol CHOFER renderiza enlace Mis Rutas y oculta enlaces de otros roles")
  void navbarRolChoferRenderizaSoloMisRutas() throws Exception {
    when(entidadesService.obtenerEntidades(any())).thenReturn(List.of());

    MockHttpSession session = new MockHttpSession();
    session.setAttribute(
        AuthController.ATRIBUTO_SESION, new SesionUsuario(21L, "carlos.chofer", "CHOFER", "token"));

    mockMvc.perform(get("/busqueda-entidades").session(session))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("/chofer/rutas")))
        .andExpect(content().string(containsString("Mis Rutas")))
        .andExpect(content().string(containsString("href=\"/cambiar-password\"")))
        .andExpect(content().string(not(containsString("/disponibles"))))
        .andExpect(content().string(not(containsString("/mis-donaciones"))))
        .andExpect(content().string(not(containsString("/entidad/donacionesAsignadas"))))
        .andExpect(content().string(not(containsString("href=\"/notificaciones\""))));
  }

  @Test
  @DisplayName("Edge Case: Usuario no autenticado no renderiza navbar dinamica ni campanita")
  void navbarUsuarioAnonimoNoRenderizaNavbarDinamicaNiCampana() throws Exception {
    when(entidadesService.obtenerEntidades(any())).thenReturn(List.of());

    mockMvc.perform(get("/busqueda-entidades"))
        .andExpect(status().isOk())
        .andExpect(content().string(not(containsString("/mis-donaciones"))))
        .andExpect(content().string(not(containsString("/disponibles"))))
        .andExpect(content().string(not(containsString("/entidad/donacionesAsignadas"))))
        .andExpect(content().string(not(containsString("href=\"/cambiar-password\""))))
        .andExpect(content().string(not(containsString("href=\"/notificaciones\""))));
  }
}
