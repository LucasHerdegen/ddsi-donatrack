package com.donatrack.frontend.controllers;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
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

import com.donatrack.frontend.dto.api.donaciones.DonacionSegmentadaDto;
import com.donatrack.frontend.dto.api.donaciones.EntidadBeneficiariaDto;
import com.donatrack.frontend.dto.vistas.NecesidadMaterialDto;
import com.donatrack.frontend.dto.vistas.RankingNecesidadesDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.dto.vistas.SubcategoriDto;
import com.donatrack.frontend.dto.vistas.SubcategoriaDto;
import com.donatrack.frontend.services.DonacionService;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.HttpClientErrorException;

@SpringBootTest
@AutoConfigureMockMvc
class DonacionesAsignacionesControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private DonacionService donacionService;

  private SesionUsuario sesionAdmin() {
    return new SesionUsuario(1L, "admin", "ADMIN", "fake-admin-jwt");
  }

  private SesionUsuario sesionDonante() {
    return new SesionUsuario(3L, "laura.gomez", "DONANTE", "fake-donante-jwt");
  }

  @Test
  @DisplayName("GET /asignaciones/2 muestra Consenso Top 10 y ambos algoritmos con puntajes")
  void verRankingAlgoritmos_MuestraConsensoYAmbosAlgoritmos() throws Exception {
    DonacionSegmentadaDto donacion = new DonacionSegmentadaDto(
        2L,
        "Sillas tapizadas",
        "EN_DEPOSITO",
        List.of(),
        List.of(),
        null,
        List.of(),
        10,
        LocalDate.now(),
        new SubcategoriaDto(30L, "Sillas y Bancos", 3L, "Mobiliario", "unidades"));

    NecesidadMaterialDto item = new NecesidadMaterialDto(
        201L,
        1L,
        "Comedor Escobar Sonrisas",
        "Sillas taller",
        "Sillas para aula",
        "Ampliación",
        10,
        0,
        10,
        0,
        true,
        false,
        null,
        new SubcategoriDto(30L, "Sillas y Bancos", "unidades"),
        1,
        0.92,
        "Similitud 95% · Ajuste volumen 100%",
        true);

    RankingNecesidadesDto consenso = new RankingNecesidadesDto(
        100L,
        "COINCIDENCIAS",
        "Coincidencias Top 10 (Consenso)",
        "Presentes en ambos algoritmos",
        LocalDateTime.now(),
        donacion,
        List.of(item));
    RankingNecesidadesDto semantica = new RankingNecesidadesDto(
        101L,
        "COMPATIBILIDAD_SEMANTICA",
        "Compatibilidad Semántica",
        "Similitud de texto y volumen",
        LocalDateTime.now(),
        donacion,
        List.of(item));
    RankingNecesidadesDto subatendidos = new RankingNecesidadesDto(
        102L,
        "PRIORIDAD_SUBATENDIDOS",
        "Prioridad a Entidades Sub-atendidas",
        "Menor asistencia trimestral",
        LocalDateTime.now(),
        donacion,
        List.of(item));

    when(donacionService.obtenerRankingAlgoritmos(2L))
        .thenReturn(List.of(consenso, semantica, subatendidos));

    mockMvc.perform(get("/asignaciones/2")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin()))
        .andExpect(status().isOk())
        .andExpect(model().attribute("permiteMatchmaking", true))
        .andExpect(model().attribute("rankingConsenso", consenso))
        .andExpect(model().attribute("rankingsAlgoritmos", List.of(semantica, subatendidos)))
        .andExpect(content().string(containsString("En depósito")))
        .andExpect(content().string(containsString("Coincidencias Top 10 (Consenso)")))
        .andExpect(content().string(containsString("Compatibilidad Semántica")))
        .andExpect(content().string(containsString("Prioridad a Entidades Sub-atendidas")))
        .andExpect(content().string(containsString("Comedor Escobar Sonrisas")))
        .andExpect(content().string(containsString("0.92 (92%)")))
        .andExpect(content().string(containsString("modal-confirmar-asignacion")))
        .andExpect(content().string(containsString("name=\"necesidadMaterialId\"")));
  }

  @Test
  @DisplayName("POST /asignaciones llama asignarDonacion una sola vez y evita doble transición")
  void confirmarAsignacion_LlamaUnicamenteAsignarDonacion() throws Exception {
    mockMvc.perform(post("/asignaciones")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin())
            .param("donacionId", "2")
            .param("necesidadMaterialId", "201"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/disponibles"))
        .andExpect(flash().attributeExists("mensajeExito"));

    verify(donacionService).asignarDonacion(any());
    verify(donacionService, never()).cambiarEstado(any(), any());
  }

  @Test
  @DisplayName("Happy Path: POST /asignaciones/ejecucion solicita batch async y vuelve a /asignaciones/{id}")
  void ejecutarMatchmaking_ConDonacionId_RedirigeConMensajeAceptacion() throws Exception {
    doNothing().when(donacionService).ejecutarAsignacion();

    mockMvc.perform(post("/asignaciones/ejecucion")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin())
            .param("donacionId", "2"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/asignaciones/2"))
        .andExpect(flash().attribute(
            "mensajeExito",
            "La solicitud de asignación de necesidades fue aceptada "
                + "y se está procesando en segundo plano."));

    verify(donacionService).ejecutarAsignacion();
  }

  @Test
  @DisplayName("Happy Path: POST /asignaciones/ejecucion sin donacionId vuelve a /disponibles con mensaje")
  void ejecutarMatchmaking_SinDonacionId_RedirigeDisponiblesConMensaje() throws Exception {
    doNothing().when(donacionService).ejecutarAsignacion();

    mockMvc.perform(post("/asignaciones/ejecucion")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/disponibles"))
        .andExpect(flash().attribute(
            "mensajeExito",
            "La solicitud de asignación de necesidades fue aceptada "
                + "y se está procesando en segundo plano."));

    verify(donacionService).ejecutarAsignacion();
  }

  @Test
  @DisplayName("Failing Path: POST /asignaciones/ejecucion con rol DONANTE redirige a /forbidden")
  void ejecutarMatchmaking_ConRolDonante_RedirigeForbidden() throws Exception {
    mockMvc.perform(post("/asignaciones/ejecucion")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionDonante()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/forbidden"));

    verify(donacionService, never()).ejecutarAsignacion();
  }

  @Test
  @DisplayName("Failing Path: POST /asignaciones/ejecucion ante 409 Conflict muestra aviso de instancia en curso")
  void ejecutarMatchmaking_CuandoYaEstaEnEjecucion_MuestraMensajeConflict() throws Exception {
    String json = "{\"mensaje\":\"Ya se encuentra una instancia de asignación de necesidades en ejecución.\","
        + "\"estado\":\"EN_EJECUCION\"}";
    HttpClientErrorException conflict = HttpClientErrorException.create(
        HttpStatus.CONFLICT,
        "Conflict",
        HttpHeaders.EMPTY,
        json.getBytes(StandardCharsets.UTF_8),
        StandardCharsets.UTF_8);
    doThrow(conflict).when(donacionService).ejecutarAsignacion();

    mockMvc.perform(post("/asignaciones/ejecucion")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/disponibles"))
        .andExpect(flash().attribute(
            "mensajeError",
            "Ya se encuentra una instancia de asignación de necesidades en ejecución."));

    verify(donacionService).ejecutarAsignacion();
  }

  @Test
  @DisplayName("Failing Path: POST /asignaciones/ejecucion ante error del servicio setea mensajeError")
  void ejecutarMatchmaking_ConErrorDeServicio_RedirigeConMensajeError() throws Exception {
    doThrow(new RuntimeException("Servicio no disponible"))
        .when(donacionService)
        .ejecutarAsignacion();

    mockMvc.perform(post("/asignaciones/ejecucion")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/disponibles"))
        .andExpect(flash().attributeExists("mensajeError"));

    verify(donacionService).ejecutarAsignacion();
  }

  @Test
  @DisplayName("POST /asignaciones sin donacionId redirige a /disponibles sin ir a /asignaciones/null")
  void confirmarAsignacion_SinDonacionId_RedirigeDisponibles() throws Exception {
    mockMvc.perform(post("/asignaciones")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/disponibles"))
        .andExpect(flash().attributeExists("mensajeError"));

    verify(donacionService, never()).asignarDonacion(any());
  }

  @Test
  @DisplayName("POST /asignaciones sin necesidadMaterialId redirige a /asignaciones/{id}")
  void confirmarAsignacion_SinNecesidadId_RedirigeAAsignacion() throws Exception {
    mockMvc.perform(post("/asignaciones")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin())
            .param("donacionId", "24"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/asignaciones/24"))
        .andExpect(flash().attributeExists("mensajeError"));

    verify(donacionService, never()).asignarDonacion(any());
  }

  @Test
  @DisplayName("GET /asignaciones/23 sin candidatas muestra unidad singular y mensaje claro tras ejecutar")
  void verRanking_SinCandidatasTrasEjecutar_MuestraMensajeClaroYUnidadSingular() throws Exception {
    DonacionSegmentadaDto sinCandidatas = new DonacionSegmentadaDto(
        23L,
        "Mesa de comedor nueva",
        "EN_DEPOSITO",
        List.of(),
        List.of(),
        null,
        List.of(),
        1,
        LocalDate.now(),
        new SubcategoriaDto(31L, "Mesas y Pupitres", 3L, "Mobiliario", "unidades"));

    when(donacionService.obtenerRankingAlgoritmos(23L)).thenReturn(List.of());
    when(donacionService.obtenerDonacionSegmentadaPorId(23L))
        .thenReturn(Optional.of(sinCandidatas));

    mockMvc.perform(get("/asignaciones/23")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin()))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Sin rankings disponibles para esta donación")))
        .andExpect(content().string(containsString("Ejecutar matchmaking ahora")))
        .andExpect(content().string(containsString(">unidad<")))
        .andExpect(content().string(not(containsString("Recalcular matchmaking"))));

    mockMvc.perform(get("/asignaciones/23")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin())
            .flashAttr("matchmakingRecienEjecutado", true))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("No se encontraron necesidades activas compatibles")))
        .andExpect(content().string(containsString("Mesas y Pupitres")))
        .andExpect(content().string(containsString(">unidad<")))
        .andExpect(content().string(not(containsString(">unidades<"))));
  }

  @Test
  @DisplayName("GET /disponibles muestra el badge #ID de cada donación en depósito")
  void verDisponibles_MuestraBadgeId() throws Exception {
    DonacionSegmentadaDto donacion = new DonacionSegmentadaDto(
        25L,
        "Lote mixto depósito",
        "EN_DEPOSITO",
        List.of(),
        List.of(),
        null,
        List.of(),
        50,
        LocalDate.now(),
        new SubcategoriaDto(10L, "No perecederos", 1L, "Alimentos", "paquetes"));

    when(donacionService.obtenerDonacionesEnDeposito(1L))
        .thenReturn(new PageImpl<>(List.of(donacion)));

    mockMvc.perform(get("/disponibles")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin()))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("#25")));
  }

  @Test
  @DisplayName("Usuario DONANTE recibe redirección a /forbidden al intentar ver /asignaciones/2")
  void verRanking_NoAdmin_RedirigeForbidden() throws Exception {
    mockMvc.perform(get("/asignaciones/2")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionDonante()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/forbidden"));
  }

  @Test
  @DisplayName("Admin al consultar /asignaciones/999999 inexistente redirige a /disponibles")
  void verRanking_DonacionInexistente_RedirigeDisponibles() throws Exception {
    when(donacionService.obtenerRankingAlgoritmos(999999L)).thenReturn(List.of());

    mockMvc.perform(get("/asignaciones/999999")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/disponibles"))
        .andExpect(flash().attribute("mensajeError", "No se encontró la donación #999999."));
  }

  @Test
  @DisplayName("Admin al consultar /asignaciones/6 ya entregada bloquea matchmaking")
  void verRanking_DonacionEntregada_BloqueaMatchmaking() throws Exception {
    DonacionSegmentadaDto entregada = new DonacionSegmentadaDto(
        6L,
        "Frazadas",
        "ENTREGADA",
        List.of(),
        List.of(),
        null,
        List.of(),
        5,
        LocalDate.now(),
        new SubcategoriaDto(31L, "Ropa de abrigo", 4L, "Indumentaria", "unidades"));

    when(donacionService.obtenerRankingAlgoritmos(6L)).thenReturn(List.of());
    when(donacionService.obtenerDonacionSegmentadaPorId(6L))
        .thenReturn(Optional.of(entregada));

    mockMvc.perform(get("/asignaciones/6")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin()))
        .andExpect(status().isOk())
        .andExpect(model().attribute("permiteMatchmaking", false))
        .andExpect(content().string(containsString("Entregada")))
        .andExpect(content().string(not(containsString("Cantidad en depósito"))))
        .andExpect(content().string(containsString(
            "Esta donación ya no está disponible para matchmaking")))
        .andExpect(content().string(not(containsString("Recalcular matchmaking"))));
  }

  @Test
  @DisplayName("H-02: GET /asignaciones redirige a /disponibles para ADMIN y protege otros roles")
  void verAsignacionesGet_RedirigeDisponiblesYProtegeRoles() throws Exception {
    mockMvc.perform(get("/asignaciones")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/disponibles"));

    mockMvc.perform(get("/asignaciones")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionDonante()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/forbidden"));

    mockMvc.perform(get("/asignaciones"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"));
  }

  @Test
  @DisplayName("GET /disponibles muestra entregas fallidas pendientes de regreso al depósito")
  void verDisponibles_MuestraEntregasFallidasPendientes() throws Exception {
    DonacionSegmentadaDto fallida = new DonacionSegmentadaDto(
        13L,
        "Pupitres escolares de madera",
        "ENTREGA_FALLIDA",
        List.of(),
        List.of(),
        new EntidadBeneficiariaDto(
            18L, "Escuela Rural N° 10", null),
        List.of(),
        15,
        LocalDate.now(),
        new SubcategoriaDto(30L, "Sillas y Bancos", 3L, "Mobiliario", "unidades"),
        "Se tocó timbre reiteradas veces y no hubo respuesta");

    when(donacionService.obtenerDonacionesEnDeposito(1L))
        .thenReturn(new PageImpl<>(List.of()));
    when(donacionService.obtenerDonacionesEntregaFallida())
        .thenReturn(List.of(fallida));

    mockMvc.perform(get("/disponibles")
            .sessionAttr(AuthController.ATRIBUTO_SESION, sesionAdmin()))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString(
            "Entregas fallidas pendientes de regreso al depósito")))
        .andExpect(content().string(containsString("Pupitres escolares de madera")))
        .andExpect(content().string(containsString(
            "Se tocó timbre reiteradas veces y no hubo respuesta")))
        .andExpect(content().string(containsString("Confirmar regreso al depósito")));
  }
}
