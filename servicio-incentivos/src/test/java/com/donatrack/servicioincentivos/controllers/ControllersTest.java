package com.donatrack.servicioincentivos.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.servicioincentivos.dto.DonacionEntregadaRequest;
import com.donatrack.servicioincentivos.dto.DonacionEventoRequest;
import com.donatrack.servicioincentivos.dto.DonanteRankingItemResponse;
import com.donatrack.servicioincentivos.dto.InsigniaResponse;
import com.donatrack.servicioincentivos.dto.InsigniaVisibilidadRequest;
import com.donatrack.servicioincentivos.dto.MisionResponse;
import com.donatrack.servicioincentivos.dto.RankingQuery;
import com.donatrack.servicioincentivos.dto.RankingResponse;
import com.donatrack.servicioincentivos.dto.Top3Request;
import com.donatrack.servicioincentivos.services.DonacionService;
import com.donatrack.servicioincentivos.services.DonanteService;
import com.donatrack.servicioincentivos.services.RankingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest
@AutoConfigureMockMvc(addFilters = false)
public class ControllersTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper mapper;

  @MockitoBean
  private DonanteService donanteService;

  @MockitoBean
  private RankingService rankingService;

  @MockitoBean
  private DonacionService donacionService;

  private Claims createClaims(String rol) {
    Claims claims = mock(Claims.class);
    when(claims.get("rol", String.class)).thenReturn(rol);
    return claims;
  }

  // DonanteController Tests
  @Test
  void testGetDonantesParaRanking() throws Exception {
    mockMvc.perform(get("/api/donantes/para-ranking/2024/5")
            .requestAttr("jwtClaims", createClaims("ADMIN")))
        .andExpect(status().isOk());
  }

  @Test
  void testGetDonantesParaRankingConDonanteRetorna403() throws Exception {
    mockMvc.perform(get("/api/donantes/para-ranking/2024/5")
            .requestAttr("jwtClaims", createClaims("DONANTE")))
        .andExpect(status().isForbidden());
  }

  @Test
  void testGetMetricas() throws Exception {
    mockMvc.perform(get("/api/donantes/1/metricas")
            .requestAttr("jwtClaims", createClaims("DONANTE")))
        .andExpect(status().isOk());
  }

  @Test
  void testGetHistorial() throws Exception {
    mockMvc.perform(get("/api/donantes/1/historial")
            .requestAttr("jwtClaims", createClaims("DONANTE")))
        .andExpect(status().isOk());
  }

  @Test
  void testGetCategoria() throws Exception {
    mockMvc.perform(get("/api/donantes/1/categoria")
            .requestAttr("jwtClaims", createClaims("DONANTE")))
        .andExpect(status().isOk());
  }

  @Test
  void testGetMision() throws Exception {
    InsigniaResponse insignia = new InsigniaResponse(
        "Donador Constante", "Otorgada por donar 3 meses seguidos", "insignia.png");
    MisionResponse expectedMision = new MisionResponse(
        "Racha de 3 meses", "Dona durante 3 meses consecutivos", 1, 3, insignia);

    when(donanteService.getMision(1L)).thenReturn(expectedMision);

    mockMvc.perform(get("/api/donantes/1/mision")
            .requestAttr("jwtClaims", createClaims("DONANTE")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nombre").value("Racha de 3 meses"))
        .andExpect(jsonPath("$.descripcion").value("Dona durante 3 meses consecutivos"))
        .andExpect(jsonPath("$.cantisdadCompletada").value(1))
        .andExpect(jsonPath("$.cantidadTotal").value(3))
        .andExpect(jsonPath("$.insignia.nombre").value("Donador Constante"));
  }

  @Test
  void testGetInsignias() throws Exception {
    mockMvc.perform(get("/api/donantes/1/insignias")
            .requestAttr("jwtClaims", createClaims("DONANTE")))
        .andExpect(status().isOk());
  }

  @Test
  void testActualizarVisibilidadInsignias() throws Exception {
    InsigniaVisibilidadRequest request = new InsigniaVisibilidadRequest(true);
    mockMvc.perform(patch("/api/donantes/1/insignias/visibilidad")
            .requestAttr("jwtClaims", createClaims("DONANTE"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(mapper.writeValueAsString(request)))
        .andExpect(status().isOk());
  }

  // RankingController Tests
  @Test
  void testGetExistentes() throws Exception {
    mockMvc.perform(get("/api/ranking/existentes")
            .requestAttr("jwtClaims", createClaims("ADMIN")))
        .andExpect(status().isOk());
  }

  @Test
  void testGetExistentesSinRolAdminRetorna403() throws Exception {
    mockMvc.perform(get("/api/ranking/existentes")
            .requestAttr("jwtClaims", createClaims("DONANTE")))
        .andExpect(status().isForbidden());
  }

  @Test
  void testGetExistentesConRolChoferRetorna403() throws Exception {
    mockMvc.perform(get("/api/ranking/existentes")
            .requestAttr("jwtClaims", createClaims("CHOFER")))
        .andExpect(status().isForbidden());
  }

  @Test
  void testRecibirEventoDonacionConRolChoferRetorna403() throws Exception {
    DonacionEventoRequest request =
        new DonacionEventoRequest(1L, 1L, "categoria", 1, LocalDate.now());
    mockMvc.perform(post("/api/donaciones")
            .requestAttr("jwtClaims", createClaims("CHOFER"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(mapper.writeValueAsString(request)))
        .andExpect(status().isForbidden());
  }

  @Test
  void testGetRanking() throws Exception {
    when(rankingService.getRanking(eq(2024), eq(5), any(RankingQuery.class)))
        .thenReturn(new PageImpl<>(Collections.emptyList()));

    mockMvc.perform(get("/api/ranking/2024/5")
            .requestAttr("jwtClaims", createClaims("ADMIN")))
        .andExpect(status().isOk());
  }

  @Test
  void testGetRankingPaginado() throws Exception {
    DonanteRankingItemResponse item = new DonanteRankingItemResponse(1, 10L, "Juan", 3);
    Page<DonanteRankingItemResponse> page =
        new PageImpl<>(List.of(item), PageRequest.of(0, 10), 1);
    when(rankingService.getRanking(eq(2024), eq(5), any(RankingQuery.class)))
        .thenReturn(page);

    mockMvc.perform(get("/api/ranking/2024/5")
            .requestAttr("jwtClaims", createClaims("ADMIN"))
            .param("page", "1")
            .param("size", "10"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].donanteId").value(10))
        .andExpect(jsonPath("$.content[0].nombre").value("Juan"))
        .andExpect(jsonPath("$.content[0].posicion").value(1))
        .andExpect(jsonPath("$.totalElements").value(1));
  }

  @Test
  void testGuardarRanking() throws Exception {
    RankingResponse request = new RankingResponse(2024, 5, Collections.emptyList());
    mockMvc.perform(post("/api/ranking/2024/5")
            .requestAttr("jwtClaims", createClaims("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(mapper.writeValueAsString(request)))
        .andExpect(status().isOk());
  }

  @Test
  void testGuardarTop3() throws Exception {
    Top3Request request = new Top3Request(2024, 5, Collections.emptyList());
    mockMvc.perform(post("/api/ranking/top3")
            .requestAttr("jwtClaims", createClaims("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(mapper.writeValueAsString(request)))
        .andExpect(status().isOk());
  }

  @Test
  void testGetTop3() throws Exception {
    mockMvc.perform(get("/api/ranking/top3/2024/5")
            .requestAttr("jwtClaims", createClaims("ADMIN")))
        .andExpect(status().isOk());
  }

  // DonacionController Tests
  @Test
  void testRecibirEventoDonacion() throws Exception {
    DonacionEventoRequest request =
        new DonacionEventoRequest(1L, 1L, "categoria", 1, LocalDate.now());
    mockMvc.perform(post("/api/donaciones")
            .requestAttr("jwtClaims", createClaims("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(mapper.writeValueAsString(request)))
        .andExpect(status().isOk());
  }

  @Test
  void testRecibirDonacionEntregada() throws Exception {
    DonacionEntregadaRequest request =
        new DonacionEntregadaRequest(1L, 1L, 1L, "categoria", 1, LocalDate.now());
    mockMvc.perform(patch("/api/donaciones/1/entregado")
            .requestAttr("jwtClaims", createClaims("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(mapper.writeValueAsString(request)))
        .andExpect(status().isOk());
  }
}
