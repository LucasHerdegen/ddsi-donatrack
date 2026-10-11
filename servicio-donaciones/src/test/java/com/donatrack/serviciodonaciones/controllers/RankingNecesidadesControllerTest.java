package com.donatrack.serviciodonaciones.controllers;

import com.donatrack.serviciodonaciones.batch.AsignacionDonacionesJob;
import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.AsignacionRankingRequestDto;
import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.RankingNecesidadesDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.services.RankingNecesidadesService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RankingNecesidadesController.class)
@AutoConfigureMockMvc(addFilters = false)
class RankingNecesidadesControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private RankingNecesidadesService rankingService;

  @MockitoBean
  private AsignacionDonacionesJob asignacionJob;

  @Autowired
  private ObjectMapper objectMapper;

  @Test
  void getRankingsPorDonacion_CuandoExistenRankings_RetornaLista() throws Exception {
    Long donacionId = 1L;
    RankingNecesidadesDto rankingDto = RankingNecesidadesDto.builder()
        .id(10L)
        .build();

    when(rankingService.getRankingsPorDonacion(eq(donacionId))).thenReturn(List.of(rankingDto));

    mockMvc.perform(get("/api/ranking/{id}", donacionId)
            .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].id").value(10L));
  }

  @Test
  void getRankingsPorDonacion_CuandoNoExistenRankings_RetornaListaVacia() throws Exception {
    Long donacionId = 999L;

    when(rankingService.getRankingsPorDonacion(eq(donacionId))).thenReturn(List.of());

    mockMvc.perform(get("/api/ranking/{id}", donacionId)
            .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().json("[]"));
  }

  @Test
  void asignarDonacion_ConRequestBodyValido_RetornaOk() throws Exception {
    Long donacionId = 1L;
    Long necesidadId = 2L;

    AsignacionRankingRequestDto requestDto = AsignacionRankingRequestDto.builder()
        .donacionId(donacionId)
        .necesidadMaterialId(necesidadId)
        .build();

    DonacionSegmentadaDto resultado = new DonacionSegmentadaDto(
        java.time.LocalDate.now(), null, "desc", null, null, null, 1, donacionId, "ASIGNACION_REALIZADA", null, null, null
    );

    when(rankingService.asignarDonacionANecesidad(eq(donacionId), eq(necesidadId)))
        .thenReturn(resultado);

    mockMvc.perform(post("/api/ranking/asignacion")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(requestDto)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(donacionId));
  }

  @Test
  void asignarDonacion_SinCamposObligatorios_RetornaBadRequest() throws Exception {
    AsignacionRankingRequestDto requestDtoInvalido = new AsignacionRankingRequestDto();

    mockMvc.perform(post("/api/ranking/asignacion")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(requestDtoInvalido)))
        .andExpect(status().isBadRequest());
  }
}
