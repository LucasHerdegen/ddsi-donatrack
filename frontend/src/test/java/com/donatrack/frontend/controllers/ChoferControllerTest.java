package com.donatrack.frontend.controllers;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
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

import com.donatrack.frontend.dto.api.logistica.ParadaChoferApiDto;
import com.donatrack.frontend.dto.api.logistica.RutaChoferApiDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.services.AutenticacionService;
import com.donatrack.frontend.services.ChoferService;
import java.time.LocalDate;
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
class ChoferControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private ChoferService choferService;

  @MockitoBean
  private AutenticacionService autenticacionService;

  private MockHttpSession sesionConRol(Long id, String username, String rol) {
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(
        AuthController.ATRIBUTO_SESION, new SesionUsuario(id, username, rol, "jwt-token"));
    return session;
  }

  @Test
  @DisplayName("Happy Path: GET /chofer/rutas como CHOFER muestra rutas, botón iniciar y form de falla")
  void verRutasComoChoferRenderizaPanel() throws Exception {
    RutaChoferApiDto ruta = new RutaChoferApiDto(
        "6520b0000000000000000002",
        "6520a0000000000000000002",
        "EF 456 GH",
        LocalDate.now(),
        360,
        80,
        true,
        List.of(
            new ParadaChoferApiDto(
                1, 4L, "ENT-004-ESCOBAR", "Calle Asborno 840", -34.35115, -58.78980,
                "PENDIENTE", null, List.of("80 paquetes - Fideos")),
            new ParadaChoferApiDto(
                2, 13L, "ENT-013-LUJAN", "Ruta Provincial 47 Km 12", -34.57030, -59.10500,
                "EN_TRASLADO", null, List.of("15 unidades - Bancos")))
    );
    when(choferService.obtenerRutasDelDia()).thenReturn(List.of(ruta));

    mockMvc.perform(get("/chofer/rutas")
            .session(sesionConRol(21L, "carlos.chofer", "CHOFER")))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(model().attribute("contenido", "chofer/rutas"))
        .andExpect(content().string(containsString("EF 456 GH")))
        .andExpect(content().string(containsString("Iniciar recorrido")))
        .andExpect(content().string(containsString("Reportar entrega fallida")))
        .andExpect(content().string(containsString("Calle Asborno 840")));
  }

  @Test
  @DisplayName("Happy Path: POST /chofer/rutas/{id}/iniciar como CHOFER inicia el traslado")
  void iniciarTrasladoComoChoferRedirigeConExito() throws Exception {
    doNothing().when(choferService).iniciarTraslado("6520b0000000000000000002");

    mockMvc.perform(post("/chofer/rutas/6520b0000000000000000002/iniciar")
            .session(sesionConRol(21L, "carlos.chofer", "CHOFER")))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/chofer/rutas"))
        .andExpect(flash().attributeExists("mensajeExito"));

    verify(choferService).iniciarTraslado("6520b0000000000000000002");
  }

  @Test
  @DisplayName("Happy Path: POST /chofer/entregas/{id}/falla con motivo registra falla")
  void registrarFallaConMotivoRedirigeConExito() throws Exception {
    doNothing().when(choferService).registrarFalla(13L, "Sede cerrada");

    mockMvc.perform(post("/chofer/entregas/13/falla")
            .session(sesionConRol(21L, "carlos.chofer", "CHOFER"))
            .param("motivo", "  Sede cerrada  "))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/chofer/rutas"))
        .andExpect(flash().attributeExists("mensajeExito"));

    verify(choferService).registrarFalla(13L, "Sede cerrada");
  }

  @Test
  @DisplayName("Failing Path: POST /chofer/entregas/{id}/falla sin motivo bloquea y no llama backend")
  void registrarFallaSinMotivoNoLlamaBackend() throws Exception {
    mockMvc.perform(post("/chofer/entregas/13/falla")
            .session(sesionConRol(21L, "carlos.chofer", "CHOFER"))
            .param("motivo", "   "))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/chofer/rutas"))
        .andExpect(flash().attributeExists("mensajeError"));

    verify(choferService, never()).registrarFalla(anyLong(), anyString());
  }

  @Test
  @DisplayName("Failing Path: GET /chofer/rutas sin sesión redirige a /login y como DONANTE a /forbidden")
  void accesoNoAutorizadoAPanelChofer() throws Exception {
    mockMvc.perform(get("/chofer/rutas"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"));

    mockMvc.perform(get("/chofer/rutas")
            .session(sesionConRol(3L, "laura.gomez", "DONANTE")))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/forbidden"));
  }

  @Test
  @DisplayName("Resilience Path: GET /chofer/rutas degrada con alerta amigable si logística está caída")
  void verRutasConLogisticaCaidaNoDevuelve500() throws Exception {
    when(choferService.obtenerRutasDelDia())
        .thenThrow(new BackendNoDisponibleException("Servicio no disponible"));

    mockMvc.perform(get("/chofer/rutas")
            .session(sesionConRol(21L, "carlos.chofer", "CHOFER")))
        .andExpect(status().isOk())
        .andExpect(model().attribute("errorServicio", "Servicio no disponible"))
        .andExpect(content().string(containsString("Servicio no disponible")));
  }

  @Test
  @DisplayName("Security Path: CHOFER recibe redirect a /forbidden en vistas de otros roles")
  void choferBloqueadoEnVistasDeOtrosRoles() throws Exception {
    MockHttpSession sesionChofer = sesionConRol(21L, "carlos.chofer", "CHOFER");

    mockMvc.perform(get("/camiones").session(sesionChofer))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/forbidden"));

    mockMvc.perform(get("/mis-donaciones").session(sesionChofer))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/forbidden"));

    mockMvc.perform(get("/mis-incentivos").session(sesionChofer))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/forbidden"));

    mockMvc.perform(get("/entidad/necesidades").session(sesionChofer))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/forbidden"));
  }

  @Test
  @DisplayName("Happy Path: Login como CHOFER redirige directamente a /chofer/rutas")
  void loginComoChoferRedirigeARutas() throws Exception {
    when(autenticacionService.login("carlos.chofer", "password123"))
        .thenReturn(new SesionUsuario(21L, "carlos.chofer", "CHOFER", "jwt-chofer"));

    mockMvc.perform(post("/login")
            .param("identificador", "carlos.chofer")
            .param("password", "password123"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/chofer/rutas"));
  }

  @Test
  @DisplayName("Security Path: Opción CHOFER solo visible/permitida en /registro para ADMIN")
  void registroChoferRestringidoAAdmin() throws Exception {
    mockMvc.perform(get("/registro"))
        .andExpect(status().isOk())
        .andExpect(content().string(not(containsString("value=\"CHOFER\""))));

    mockMvc.perform(post("/registro")
            .param("username", "intruso.chofer")
            .param("email", "intruso@mail.com")
            .param("password", "Password123!")
            .param("confirmacionPassword", "Password123!")
            .param("tipoCuenta", "CHOFER"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/forbidden"));

    verify(autenticacionService, never()).registrar(anyString(), anyString(), anyString(), anyString());

    MockHttpSession sesionAdmin = sesionConRol(1L, "admin", "ADMIN");
    when(autenticacionService.registrar("nuevo.chofer", "nuevo.chofer@donatrack.org",
        "Password123!", "CHOFER"))
        .thenReturn(new SesionUsuario(25L, "nuevo.chofer", "CHOFER", "jwt-nuevo"));

    mockMvc.perform(post("/registro")
            .session(sesionAdmin)
            .param("username", "nuevo.chofer")
            .param("email", "nuevo.chofer@donatrack.org")
            .param("password", "Password123!")
            .param("confirmacionPassword", "Password123!")
            .param("tipoCuenta", "CHOFER"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/registro"))
        .andExpect(flash().attributeExists("mensajeExito"));
  }

  @Test
  @DisplayName("Happy Path: ADMIN ve encabezado de Administración y botón regresar al depósito")
  void verRutasComoAdminMuestraEncabezadoYBotonesDeposito() throws Exception {
    RutaChoferApiDto ruta = new RutaChoferApiDto(
        "6520b0000000000000000001",
        "6520a0000000000000000001",
        "AB 123 CD",
        LocalDate.now(),
        180,
        45,
        false,
        List.of(
            new ParadaChoferApiDto(
                1, 11L, "ENT-011", "Calle Asborno 840", -34.35, -58.78,
                "NO_RECIBIDA", "Sede cerrada", List.of("20 unidades - Quesos")),
            new ParadaChoferApiDto(
                2, 10L, "ENT-010", "Mitre 3420", -34.57, -58.53,
                "DEVUELTA_DEPOSITO", null, List.of("25 unidades - Frazadas"))));
    when(choferService.obtenerRutasDelDia()).thenReturn(List.of(ruta));

    mockMvc.perform(get("/chofer/rutas")
            .session(sesionConRol(1L, "admin", "ADMIN")))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Panel de Logística — Administración")))
        .andExpect(content().string(containsString("Confirmar regreso al depósito")))
        .andExpect(content().string(containsString("Señalada para regresar al depósito")))
        .andExpect(content().string(containsString("Devuelta al depósito")));
  }

  @Test
  @DisplayName("Happy + RBAC: POST /chofer/entregas/{id}/deposito solo permitido para ADMIN")
  void regresarDepositoSoloAdminYRedirigeSegunOrigen() throws Exception {
    mockMvc.perform(post("/chofer/entregas/11/deposito"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"));

    mockMvc.perform(post("/chofer/entregas/11/deposito")
            .session(sesionConRol(21L, "carlos.chofer", "CHOFER")))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/forbidden"));

    verify(choferService, never()).regresarDeposito(anyLong());

    doNothing().when(choferService).regresarDeposito(11L);

    mockMvc.perform(post("/chofer/entregas/11/deposito")
            .session(sesionConRol(1L, "admin", "ADMIN")))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/chofer/rutas"))
        .andExpect(flash().attributeExists("mensajeExito"));

    mockMvc.perform(post("/chofer/entregas/11/deposito")
            .param("origen", "disponibles")
            .session(sesionConRol(1L, "admin", "ADMIN")))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/disponibles"))
        .andExpect(flash().attributeExists("mensajeExito"));
  }
}
