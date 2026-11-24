package com.donatrack.frontend.controllers;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.donatrack.frontend.dto.vistas.CategoriaDonanteDto;
import com.donatrack.frontend.dto.vistas.InsigniaDto;
import com.donatrack.frontend.dto.vistas.MisionDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.services.IncentivosService;
import com.donatrack.frontend.services.NotificacionesService;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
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
public class IncentivosControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private IncentivosService incentivosService;

  @MockitoBean
  private NotificacionesService notificacionesService;

  @Test
  @DisplayName("Happy Path: GET /mis-incentivos muestra categorias alcanzadas, actual, misiones e insignias con url")
  void verIncentivosConDatosCompletos() throws Exception {
    SesionUsuario sesion = new SesionUsuario(1L, "donante1", "DONANTE", "fake-token");
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(AuthController.ATRIBUTO_SESION, sesion);

    List<CategoriaDonanteDto> categorias = List.of(
        new CategoriaDonanteDto(
            "Colaborador",
            "Para aquellos que inician su compromiso y realizan donaciones de forma constante.",
            false,
            true),
        new CategoriaDonanteDto(
            "Sostenedor",
            "Para donantes activos.",
            true,
            true),
        new CategoriaDonanteDto(
            "Transformador",
            "Para donantes con un impacto extraordinario y trayectoria constante en la comunidad.",
            false,
            false)
    );
    List<MisionDto> misiones = List.of(
        new MisionDto("Primera Donación", "Realiza tu primera donación a una entidad", 1, 1, true)
    );
    List<InsigniaDto> insignias = List.of(
        new InsigniaDto(
            "Gran Corazón",
            "Otorgada por solidaridad",
            "/img/insignias/corazon.png",
            true,
            LocalDate.of(2026, 11, 20),
            "https://mastodon.social/@donatrack/999")
    );

    when(incentivosService.obtenerCategorias(any())).thenReturn(categorias);
    when(incentivosService.obtenerMisiones(any())).thenReturn(misiones);
    when(incentivosService.obtenerInsignias(any())).thenReturn(insignias);
    when(incentivosService.obtenerVisibilidadInsignias(any())).thenReturn(Optional.of(true));

    mockMvc.perform(get("/mis-incentivos").session(session))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(content().string(containsString("Colaborador")))
        .andExpect(content().string(containsString("Alcanzada")))
        .andExpect(content().string(containsString("Categoría Actual")))
        .andExpect(content().string(containsString("Transformador")))
        .andExpect(content().string(containsString("No alcanzada")))
        .andExpect(content().string(containsString("Primera Donación")))
        .andExpect(content().string(containsString("Gran Corazón")))
        .andExpect(content().string(containsString("Otorgada por solidaridad")))
        .andExpect(content().string(containsString("20/11/2026")))
        .andExpect(content().string(containsString("https://mastodon.social/@donatrack/999")))
        .andExpect(content().string(containsString("Ocultar insignias")))
        .andExpect(content().string(containsString("border-b-primary")))
        .andExpect(content().string(containsString("border-l-slate-200")));
  }

  @Test
  @DisplayName("Happy Path: GET /mis-incentivos?tab=misiones renderiza tab Misiones activo desde SSR")
  void verIncentivosConTabMisionesActivaDesdeSsr() throws Exception {
    SesionUsuario sesion = new SesionUsuario(7L, "valentina.garcia", "DONANTE", "fake-token");
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(AuthController.ATRIBUTO_SESION, sesion);

    when(incentivosService.obtenerCategorias(any())).thenReturn(List.of());
    when(incentivosService.obtenerMisiones(any())).thenReturn(List.of());
    when(incentivosService.obtenerInsignias(any())).thenReturn(List.of());
    when(incentivosService.obtenerVisibilidadInsignias(any())).thenReturn(Optional.of(true));

    mockMvc.perform(get("/mis-incentivos").param("tab", "misiones").session(session))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("id=\"tab-btn-misiones\"")))
        .andExpect(content().string(containsString("border-l-slate-200")))
        .andExpect(content().string(containsString("border-b-primary")));
  }

  @Test
  @DisplayName("Happy Path / Empty States: GET /mis-incentivos sin misiones ni insignias muestra mensajes vacios explicativos")
  void verIncentivosSinMisionesNiInsigniasMuestraEmptyStates() throws Exception {
    SesionUsuario sesion = new SesionUsuario(1L, "donante1", "DONANTE", "fake-token");
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(AuthController.ATRIBUTO_SESION, sesion);

    when(incentivosService.obtenerCategorias(any())).thenReturn(List.of());
    when(incentivosService.obtenerMisiones(any())).thenReturn(List.of());
    when(incentivosService.obtenerInsignias(any())).thenReturn(List.of());

    mockMvc.perform(get("/mis-incentivos").session(session))
        .andExpect(status().isOk())
        .andExpect(view().name("layout/base"))
        .andExpect(content().string(
            containsString("Cuando tengas misiones para completar aparecerán acá.")))
        .andExpect(content().string(containsString("Cuando consigas insignias las vas a ver acá.")));
  }

  @Test
  @DisplayName("Happy Path: Donante que completó todas las misiones ve mensaje de logro completo")
  void verIncentivosConTodasLasMisionesCompletadas() throws Exception {
    SesionUsuario sesion = new SesionUsuario(3L, "laura", "DONANTE", "fake-token");
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(AuthController.ATRIBUTO_SESION, sesion);

    when(incentivosService.obtenerCategorias(any())).thenReturn(
        List.of(new CategoriaDonanteDto("Transformador", "Máximo nivel", true, true)));
    when(incentivosService.obtenerMisiones(any())).thenReturn(List.of());
    when(incentivosService.obtenerInsignias(any())).thenReturn(
        List.of(new InsigniaDto("Primera", "star.svg", true)));

    mockMvc.perform(get("/mis-incentivos").session(session))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("¡Completaste todas las misiones disponibles!")));
  }

  @Test
  @DisplayName("Degradación: GET /mis-incentivos con backend caído muestra aviso controlado")
  void verIncentivosConBackendCaido() throws Exception {
    SesionUsuario sesion = new SesionUsuario(3L, "laura", "DONANTE", "fake-token");
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(AuthController.ATRIBUTO_SESION, sesion);

    when(incentivosService.obtenerCategorias(any()))
        .thenThrow(new BackendNoDisponibleException("Servicio caído"));

    mockMvc.perform(get("/mis-incentivos").session(session))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("El servicio de incentivos no está disponible")))
        .andExpect(content().string(containsString("Reintentar")))
        .andExpect(content().string(not(containsString("Sin categorías"))))
        .andExpect(content().string(not(containsString("Sin misiones activas"))))
        .andExpect(content().string(not(containsString("Sin insignias aún"))));
  }

  @Test
  @DisplayName("Happy Path y Seguridad: POST /mis-incentivos/insignias/visibilidad actualiza y redirige")
  void actualizarVisibilidadInsignias() throws Exception {
    SesionUsuario sesion = new SesionUsuario(3L, "laura", "DONANTE", "fake-token");
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(AuthController.ATRIBUTO_SESION, sesion);

    mockMvc.perform(post("/mis-incentivos/insignias/visibilidad")
            .param("visible", "false")
            .session(session))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/mis-incentivos?tab=insignias"))
        .andExpect(flash().attributeExists("mensajeExito"));

    verify(incentivosService).actualizarVisibilidadInsignias(sesion, false);

    doThrow(new BackendNoDisponibleException("caído"))
        .when(incentivosService).actualizarVisibilidadInsignias(sesion, true);

    mockMvc.perform(post("/mis-incentivos/insignias/visibilidad")
            .param("visible", "true")
            .session(session))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/mis-incentivos?tab=insignias"))
        .andExpect(flash().attributeExists("mensajeError"));
  }

  @Test
  @DisplayName("Edge Case: GET y POST /mis-incentivos sin sesion redirigen a /login y rol no donante a /forbidden")
  void verIncentivosSinSesionOConRolInvalido() throws Exception {
    mockMvc.perform(get("/mis-incentivos"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"));

    mockMvc.perform(post("/mis-incentivos/insignias/visibilidad").param("visible", "true"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"));

    MockHttpSession adminSession = new MockHttpSession();
    adminSession.setAttribute(
        AuthController.ATRIBUTO_SESION, new SesionUsuario(1L, "admin", "ADMIN", "token"));

    mockMvc.perform(post("/mis-incentivos/insignias/visibilidad")
            .param("visible", "true")
            .session(adminSession))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/forbidden"));

    verifyNoInteractions(incentivosService);
  }
}
