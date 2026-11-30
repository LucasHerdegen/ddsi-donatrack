package com.donatrack.frontend.controllers;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.donatrack.frontend.dto.api.donaciones.PaginaDeDonantes;
import com.donatrack.frontend.dto.api.donaciones.UbicacionDto;
import com.donatrack.frontend.dto.vistas.DonanteDto;
import com.donatrack.frontend.dto.vistas.MetricasDonanteDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.dto.vistas.TipoDonante;
import com.donatrack.frontend.services.DonanteService;
import com.donatrack.frontend.services.NotificacionesService;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
public class DonanteControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private DonanteService donanteService;

  @MockitoBean
  private NotificacionesService notificacionesService;

  private MockHttpSession adminSession;

  @BeforeEach
  void setUp() {
    adminSession = new MockHttpSession();
    adminSession.setAttribute(AuthController.ATRIBUTO_SESION,
        new SesionUsuario(1L, "admin", "ADMIN", "token123"));
  }

  private List<DonanteDto> crearDonantes(int cantidad) {
    List<DonanteDto> lista = new ArrayList<>();
    for (int i = 1; i <= cantidad; i++) {
      lista.add(new DonanteDto(
          (long) i,
          "Donante " + i,
          "Apellido " + i,
          LocalDateTime.of(1990, 1, 1, 0, 0),
          2012345678L + i,
          "MASCULINO",
          new UbicacionDto(-34.6037, -58.3816, "Palermo"),
          "Empresa " + i,
          "Tecnologia",
          TipoDonante.PERSONA
      ));
    }
    return lista;
  }

  @Test
  @DisplayName("Happy Path: GET /donantes pagina 1 retorna 6 donantes y totalPages 2")
  void verDonantesPaginacionPrimeraPagina() throws Exception {
    PaginaDeDonantes pagina = new PaginaDeDonantes(crearDonantes(6), 2, 12, 6, 1);
    when(donanteService.obtenerDontantes(any())).thenReturn(pagina);

    mockMvc.perform(get("/donantes")
            .session(adminSession)
            .param("page", "1")
            .param("size", "6"))
        .andExpect(status().isOk())
        .andExpect(view().name("donantes/donantes"))
        .andExpect(model().attribute("currentPage", 1))
        .andExpect(model().attribute("totalPages", 2))
        .andExpect(model().attribute("donantes", hasSize(6)));

    verify(donanteService).obtenerDontantes(any());
  }

  @Test
  @DisplayName("Happy Path: GET /donantes pagina 2 con parametro numerico")
  void verDonantesPaginacionSegundaPagina() throws Exception {
    PaginaDeDonantes pagina = new PaginaDeDonantes(crearDonantes(6), 2, 12, 6, 2);
    when(donanteService.obtenerDontantes(any())).thenReturn(pagina);

    mockMvc.perform(get("/donantes")
            .session(adminSession)
            .param("page", "2")
            .param("size", "6"))
        .andExpect(status().isOk())
        .andExpect(view().name("donantes/donantes"))
        .andExpect(model().attribute("currentPage", 2))
        .andExpect(model().attribute("totalPages", 2));

    verify(donanteService).obtenerDontantes(any());
  }

  @Test
  @DisplayName("Edge Case: parametro page con guiones bajos '__2__' es saneado a 2")
  void verDonantesParametroConGuionesBajos() throws Exception {
    PaginaDeDonantes pagina = new PaginaDeDonantes(crearDonantes(6), 2, 12, 6, 2);
    when(donanteService.obtenerDontantes(any())).thenReturn(pagina);

    mockMvc.perform(get("/donantes")
            .session(adminSession)
            .param("page", "__2__")
            .param("size", "6"))
        .andExpect(status().isOk())
        .andExpect(view().name("donantes/donantes"))
        .andExpect(model().attribute("currentPage", 2))
        .andExpect(model().attribute("totalPages", 2));

    verify(donanteService).obtenerDontantes(any());
  }

  @Test
  @DisplayName("Edge Case: parametro page no numerico o 'PAGE' es saneado al valor por defecto 1")
  void verDonantesParametroNoNumerico() throws Exception {
    PaginaDeDonantes pagina = new PaginaDeDonantes(crearDonantes(6), 2, 12, 6, 1);
    when(donanteService.obtenerDontantes(any())).thenReturn(pagina);

    mockMvc.perform(get("/donantes")
            .session(adminSession)
            .param("page", "PAGE")
            .param("size", "6"))
        .andExpect(status().isOk())
        .andExpect(view().name("donantes/donantes"))
        .andExpect(model().attribute("currentPage", 1))
        .andExpect(model().attribute("totalPages", 2));

    verify(donanteService).obtenerDontantes(any());
  }

  @Test
  @DisplayName("Verificacion HTML: enlaces de paginacion estan limpios sin 'PAGE' ni '__2__'")
  void verDonantesRenderizadoPaginacionLimpia() throws Exception {
    PaginaDeDonantes pagina = new PaginaDeDonantes(crearDonantes(6), 2, 12, 6, 1);
    when(donanteService.obtenerDontantes(any())).thenReturn(pagina);

    mockMvc.perform(get("/donantes")
            .session(adminSession)
            .param("page", "1")
            .param("size", "6"))
        .andExpect(status().isOk())
        .andExpect(content().string(not(containsString("page=PAGE"))))
        .andExpect(content().string(not(containsString("page=__2__"))))
        .andExpect(content().string(containsString("page=2")));

    verify(donanteService).obtenerDontantes(any());
  }

  @Test
  @DisplayName("Seguridad: GET /donantes sin sesión redirige a /login")
  void verDonantesSinSesionRedirigeHaciaLogin() throws Exception {
    mockMvc.perform(get("/donantes"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"));
  }

  @Test
  @DisplayName("Failure Path: POST /donantes/importar muestra mensaje limpio sin JSON crudo")
  void importarCsvInvalidoMuestraMensajeLimpio() throws Exception {
    MockMultipartFile file = new MockMultipartFile(
        "file", "invalido.txt", "text/plain", "hola".getBytes(StandardCharsets.UTF_8));
    doThrow(new IllegalArgumentException("El archivo seleccionado debe tener extensión .csv."))
        .when(donanteService).importarDonantesPorCsv(any());

    mockMvc.perform(multipart("/donantes/importar")
            .file(file)
            .session(adminSession))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/donantes"))
        .andExpect(flash().attribute(
            "mensajeError", "El archivo seleccionado debe tener extensión .csv."));
  }

  @Test
  @DisplayName("Happy Path: GET /donantes con seleccionadoId ausente lo antepone al inicio")
  void verDonantesConSeleccionadoIdAusenteEnPagina() throws Exception {
    PaginaDeDonantes pagina = new PaginaDeDonantes(crearDonantes(6), 2, 12, 6, 1);
    when(donanteService.obtenerDontantes(any())).thenReturn(pagina);

    DonanteDto donanteNuevo = new DonanteDto(
        99L,
        "Maria",
        "Perez",
        LocalDateTime.of(1995, 5, 20, 0, 0),
        38123456L,
        "FEMENINO",
        new UbicacionDto(-34.6037, -58.3816, "Caballito"),
        null,
        null,
        TipoDonante.PERSONA
    );
    when(donanteService.obtenerDonantePorId(99L)).thenReturn(donanteNuevo);

    mockMvc.perform(get("/donantes")
            .session(adminSession)
            .param("seleccionadoId", "99"))
        .andExpect(status().isOk())
        .andExpect(view().name("donantes/donantes"))
        .andExpect(model().attribute("seleccionadoId", 99L))
        .andExpect(model().attribute("donantes", hasSize(7)))
        .andExpect(content().string(containsString("Seleccionado / Recién registrado")))
        .andExpect(content().string(containsString("donante-card-99")));

    verify(donanteService).obtenerDontantes(any());
    verify(donanteService).obtenerDonantePorId(99L);
  }

  @Test
  @DisplayName("Happy Path: GET /donantes con seleccionadoId presente lo mueve a primera posicion")
  void verDonantesConSeleccionadoIdPresenteEnPagina() throws Exception {
    PaginaDeDonantes pagina = new PaginaDeDonantes(crearDonantes(6), 2, 12, 6, 1);
    when(donanteService.obtenerDontantes(any())).thenReturn(pagina);

    mockMvc.perform(get("/donantes")
            .session(adminSession)
            .param("seleccionadoId", "3"))
        .andExpect(status().isOk())
        .andExpect(view().name("donantes/donantes"))
        .andExpect(model().attribute("seleccionadoId", 3L))
        .andExpect(model().attribute("donantes", hasSize(6)))
        .andExpect(content().string(containsString("Seleccionado / Recién registrado")))
        .andExpect(content().string(containsString("donante-card-3")));

    verify(donanteService).obtenerDontantes(any());
  }

  @Test
  @DisplayName("Happy Path: GET /donantes/{id}?origen=rankings conserva regreso al ranking filtrado")
  void verPerfilDesdeRankingMuestraVolverAlRanking() throws Exception {
    DonanteDto donante = crearDonantes(1).getFirst();
    when(donanteService.obtenerDonantePorId(3L)).thenReturn(donante);

    mockMvc.perform(get("/donantes/3")
            .session(adminSession)
            .param("origen", "rankings")
            .param("anio", "2026")
            .param("mes", "10"))
        .andExpect(status().isOk())
        .andExpect(view().name("donantes/perfil"))
        .andExpect(content().string(containsString("Volver al ranking")))
        .andExpect(content().string(containsString("/rankings?anio=2026&amp;mes=10")));
  }

  @Test
  @DisplayName("H-03: GET /donantes/{id} con tipoDonante nulo y documento 0 renderiza sin error")
  void verPerfilDonanteConTipoNuloRenderizaSinExcepcion() throws Exception {
    DonanteDto incompleto = new DonanteDto(
        32L, null, null, null, 0L, null, null, null, null, null);
    when(donanteService.obtenerDonantePorId(32L)).thenReturn(incompleto);
    when(donanteService.buscarMetricasDeDonante(32L)).thenReturn(Optional.empty());

    mockMvc.perform(get("/donantes/32").session(adminSession))
        .andExpect(status().isOk())
        .andExpect(view().name("donantes/perfil"))
        .andExpect(content().string(containsString("Perfil sin completar")))
        .andExpect(content().string(containsString("Sin tipo asignado")))
        .andExpect(content().string(not(containsString("CUIT:"))));
  }

  @Test
  @DisplayName("H-03: GET /donantes con tarjeta incompleta (tipo null) no muestra CUIT 0")
  void verDonantesConTarjetaIncompletaNoMuestraCuitCero() throws Exception {
    DonanteDto incompleto = new DonanteDto(
        32L, null, null, null, 0L, null, null, null, null, null);
    PaginaDeDonantes pagina = new PaginaDeDonantes(List.of(incompleto), 1, 1, 6, 1);
    when(donanteService.obtenerDontantes(any())).thenReturn(pagina);

    mockMvc.perform(get("/donantes").session(adminSession))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Perfil sin completar")))
        .andExpect(content().string(containsString("Datos pendientes")))
        .andExpect(content().string(not(containsString("CUIT:"))));
  }

  @Test
  @DisplayName("H-05: GET /mi-impacto muestra el nombre real del perfil en lugar del email")
  void verMiImpactoMuestraNombreDelPerfilCuandoExiste() throws Exception {
    MockHttpSession donanteSession = new MockHttpSession();
    donanteSession.setAttribute(
        AuthController.ATRIBUTO_SESION,
        new SesionUsuario(35L, "qa.flujo1.humana@example.com", "DONANTE", "token-donante"));

    DonanteDto perfil = new DonanteDto(
        35L, "Valentín", "Quiroga", null, 49881001L, null, null, null, null, TipoDonante.PERSONA);
    when(donanteService.obtenerMiPerfil()).thenReturn(Optional.of(perfil));
    when(donanteService.buscarMetricasDeDonante(35L))
        .thenReturn(Optional.of(new MetricasDonanteDto(0L, 0L, 0, Map.of())));

    mockMvc.perform(get("/mi-impacto").session(donanteSession))
        .andExpect(status().isOk())
        .andExpect(model().attribute("usuarioNombre", "Valentín Quiroga"))
        .andExpect(content().string(containsString("Valentín Quiroga")));
  }

  @Test
  @DisplayName("Degradación (H-02): /donantes/{id} sin métricas oculta KPIs en cero y gráfico")
  void verPerfilDonanteSinMetricasOcultaTarjetasCeroYGrafico() throws Exception {
    DonanteDto donante = crearDonantes(1).getFirst();
    when(donanteService.obtenerDonantePorId(3L)).thenReturn(donante);
    when(donanteService.buscarMetricasDeDonante(3L)).thenReturn(Optional.empty());

    mockMvc.perform(get("/donantes/3").session(adminSession))
        .andExpect(status().isOk())
        .andExpect(view().name("donantes/perfil"))
        .andExpect(model().attribute("metricasDisponibles", false))
        .andExpect(content().string(containsString(
            "Las métricas de participación no están disponibles en este momento.")))
        .andExpect(content().string(not(containsString("Total Donaciones"))))
        .andExpect(content().string(not(containsString("Organizaciones Ayudadas"))))
        .andExpect(content().string(not(containsString(
            "Cantidad de donaciones de los últimos 12 meses"))));
  }
}
