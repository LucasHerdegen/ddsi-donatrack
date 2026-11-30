package com.donatrack.serviciodonaciones.controllers;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.AsignacionRankingRequestDto;
import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.RankingNecesidadesDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.exceptions.DonacionNullException;
import com.donatrack.serviciodonaciones.services.RankingNecesidadesService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(RankingNecesidadesController.class)
@AutoConfigureMockMvc(addFilters = false)
class RankingNecesidadesControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private RankingNecesidadesService rankingService;

  @Autowired
  private ObjectMapper objectMapper;

  private Claims createClaims(String rol) {
    Claims claims = mock(Claims.class);
    when(claims.get("rol", String.class)).thenReturn(rol);
    return claims;
  }

  @Test
  @DisplayName("Happy Path: GET /api/ranking/{id} con rol ADMIN retorna rankings (200 OK)")
  void getRankingsPorDonacion_ConRolAdmin_RetornaLista() throws Exception {
    Long donacionId = 1L;
    RankingNecesidadesDto rankingDto = RankingNecesidadesDto.builder()
        .id(10L)
        .build();

    when(rankingService.getRankingsPorDonacion(eq(donacionId))).thenReturn(List.of(rankingDto));

    mockMvc.perform(get("/api/ranking/{id}", donacionId)
            .requestAttr("jwtClaims", createClaims("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].id").value(10L));
  }

  @Test
  @DisplayName("Failing/Security Path: GET /api/ranking/{id} con rol DONANTE retorna 403 Forbidden")
  void getRankingsPorDonacion_ConRolDonante_RetornaForbidden() throws Exception {
    Long donacionId = 1L;

    mockMvc.perform(get("/api/ranking/{id}", donacionId)
            .requestAttr("jwtClaims", createClaims("DONANTE"))
            .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("Failing/Security Path: GET /api/ranking/{id} sin claims retorna 403 Forbidden")
  void getRankingsPorDonacion_SinClaims_RetornaForbidden() throws Exception {
    mockMvc.perform(get("/api/ranking/{id}", 1L)
            .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("Happy Path: GET /api/ranking/{id} con rol ADMIN y sin resultados retorna lista vacía (200 OK)")
  void getRankingsPorDonacion_CuandoNoExistenRankings_RetornaListaVacia() throws Exception {
    Long donacionId = 999L;

    when(rankingService.getRankingsPorDonacion(eq(donacionId))).thenReturn(List.of());

    mockMvc.perform(get("/api/ranking/{id}", donacionId)
            .requestAttr("jwtClaims", createClaims("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().json("[]"));
  }

  @Test
  @DisplayName("Happy Path: POST /api/ranking/asignacion con rol ADMIN asigna donación (200 OK)")
  void asignarDonacion_ConRolAdmin_RetornaOk() throws Exception {
    Long donacionId = 1L;
    Long necesidadId = 2L;

    AsignacionRankingRequestDto requestDto = AsignacionRankingRequestDto.builder()
        .donacionId(donacionId)
        .necesidadMaterialId(necesidadId)
        .build();

    DonacionSegmentadaDto resultado = new DonacionSegmentadaDto(
        LocalDate.now(), null, "desc", null, null, null, 1, donacionId, "ASIGNACION_REALIZADA", null, null, null
    );

    when(rankingService.asignarDonacionANecesidad(eq(donacionId), eq(necesidadId)))
        .thenReturn(resultado);

    mockMvc.perform(post("/api/ranking/asignacion")
            .requestAttr("jwtClaims", createClaims("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(requestDto)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(donacionId));
  }

  @Test
  @DisplayName("Failing/Security Path: POST /api/ranking/asignacion con rol DONANTE retorna 403 Forbidden")
  void asignarDonacion_ConRolDonante_RetornaForbidden() throws Exception {
    AsignacionRankingRequestDto requestDto = AsignacionRankingRequestDto.builder()
        .donacionId(1L)
        .necesidadMaterialId(2L)
        .build();

    mockMvc.perform(post("/api/ranking/asignacion")
            .requestAttr("jwtClaims", createClaims("DONANTE"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(requestDto)))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("Happy Path: POST /api/ranking/asignacion sin campos obligatorios con rol ADMIN retorna 400 Bad Request")
  void asignarDonacion_SinCamposObligatorios_RetornaBadRequest() throws Exception {
    AsignacionRankingRequestDto requestDtoInvalido = new AsignacionRankingRequestDto();

    mockMvc.perform(post("/api/ranking/asignacion")
            .requestAttr("jwtClaims", createClaims("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(requestDtoInvalido)))
        .andExpect(status().isBadRequest());
  }

  @Test
  @DisplayName("Happy Path: POST /api/ranking/ejecucion con rol ADMIN dispara job async (202 Accepted)")
  void ejecutarAsignacion_ConRolAdmin_RetornaAccepted() throws Exception {
    when(rankingService.ejecutarAsignacionAsync()).thenReturn(true);

    mockMvc.perform(post("/api/ranking/ejecucion")
            .requestAttr("jwtClaims", createClaims("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isAccepted())
        .andExpect(jsonPath("$.estado").value("ACEPTADA"))
        .andExpect(jsonPath("$.mensaje").value(
            "Solicitud de asignación de necesidades aceptada para procesamiento asíncrono"));

    verify(rankingService).ejecutarAsignacionAsync();
  }

  @Test
  @DisplayName("Failing Path: POST /api/ranking/ejecucion cuando ya hay instancia corriendo retorna 409 Conflict")
  void ejecutarAsignacion_CuandoYaEstaEjecutando_RetornaConflict() throws Exception {
    when(rankingService.ejecutarAsignacionAsync()).thenReturn(false);

    mockMvc.perform(post("/api/ranking/ejecucion")
            .requestAttr("jwtClaims", createClaims("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.estado").value("EN_EJECUCION"))
        .andExpect(jsonPath("$.mensaje").value(
            "Ya se encuentra una instancia de asignación de necesidades en ejecución."));

    verify(rankingService).ejecutarAsignacionAsync();
  }

  @Test
  @DisplayName("Failing/Security Path: POST /api/ranking/ejecucion con rol ENTIDAD_BENEFICIARIA retorna 403 Forbidden")
  void ejecutarAsignacion_ConRolEntidad_RetornaForbidden() throws Exception {
    mockMvc.perform(post("/api/ranking/ejecucion")
            .requestAttr("jwtClaims", createClaims("ENTIDAD_BENEFICIARIA"))
            .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isForbidden());

    verify(rankingService, never()).ejecutarAsignacionAsync();
  }

  @Test
  @DisplayName("Failing/Security Path: POST /api/rankings/ejecucion sin claims retorna 403 Forbidden")
  void ejecutarAsignacion_SinClaims_RetornaForbidden() throws Exception {
    mockMvc.perform(post("/api/rankings/ejecucion")
            .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isForbidden());

    verify(rankingService, never()).ejecutarAsignacionAsync();
  }

  @Test
  @DisplayName("Happy Path: endpoints plurales /api/rankings/* compatibles con api-gateway")
  void endpointsPluralesRankings_ConRolAdmin_FuncionanCorrectamente() throws Exception {
    RankingNecesidadesDto rankingDto = RankingNecesidadesDto.builder().id(11L).build();
    when(rankingService.getRankingsPorDonacion(2L)).thenReturn(List.of(rankingDto));

    mockMvc.perform(get("/api/rankings/2")
            .requestAttr("jwtClaims", createClaims("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(11L));

    when(rankingService.ejecutarAsignacionAsync()).thenReturn(true);

    mockMvc.perform(post("/api/rankings/ejecucion")
            .requestAttr("jwtClaims", createClaims("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isAccepted())
        .andExpect(jsonPath("$.estado").value("ACEPTADA"));

    verify(rankingService).ejecutarAsignacionAsync();

    mockMvc.perform(get("/api/rankings/2")
            .requestAttr("jwtClaims", createClaims("DONANTE"))
            .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("Failing Path: POST /api/rankings/asignacion con donación inexistente devuelve 404 con mensaje")
  void asignarDonacion_DonacionInexistente_Retorna404ConMensaje() throws Exception {
    AsignacionRankingRequestDto requestDto = AsignacionRankingRequestDto.builder()
        .donacionId(999999L)
        .necesidadMaterialId(4L)
        .build();

    when(rankingService.asignarDonacionANecesidad(eq(999999L), eq(4L)))
        .thenThrow(new DonacionNullException("Donación con id 999999 no encontrada"));

    mockMvc.perform(post("/api/rankings/asignacion")
            .requestAttr("jwtClaims", createClaims("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(requestDto)))
        .andExpect(status().isNotFound())
        .andExpect(content().string("Donación con id 999999 no encontrada"));
  }
}
