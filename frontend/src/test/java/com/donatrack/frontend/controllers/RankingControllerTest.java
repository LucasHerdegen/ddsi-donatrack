package com.donatrack.frontend.controllers;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.donatrack.frontend.dto.vistas.DonanteRankingDto;
import com.donatrack.frontend.dto.vistas.RankingExistenteDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.services.CalculoRankingService;
import com.donatrack.frontend.services.RankingService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
public class RankingControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private RankingService rankingService;

  @MockitoBean
  private CalculoRankingService calculoRankingService;

  private MockHttpSession sesionDe(String rol) {
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(
        AuthController.ATRIBUTO_SESION,
        new SesionUsuario(1L, "admin", rol, "fake-token"));
    return session;
  }

  @Test
  @DisplayName("Happy Path: Administrador consulta rankings existentes y visualiza la lista")
  void obtenerVistaRankingExitoso() throws Exception {
    List<RankingExistenteDto> existentes = List.of(new RankingExistenteDto(2026, 11));
    DonanteRankingDto donante = new DonanteRankingDto(1L, 1L, "Laura Gomez", 15L);
    when(rankingService.obtenerRankingsExistentes()).thenReturn(existentes);
    when(rankingService.obtenerRanking(eq(2026L), eq(11L), any()))
        .thenReturn(new PageImpl<>(List.of(donante)));

    mockMvc.perform(get("/rankings").session(sesionDe("ADMIN")))
        .andExpect(status().isOk())
        .andExpect(view().name("ranking/ranking"))
        .andExpect(model().attribute("servicioNoDisponible", false))
        .andExpect(model().attribute("rankingsExistentes", existentes))
        .andExpect(model().attribute("donante", List.of(donante)))
        .andExpect(content().string(containsString("Ranking de Donantes")))
        .andExpect(content().string(containsString("id=\"iconoCalcularRanking\"")));

    verify(rankingService).obtenerRankingsExistentes();
    verify(rankingService).obtenerRanking(eq(2026L), eq(11L), any());
  }

  @Test
  @DisplayName("Edge Path: Período sin datos muestra estado vacío y no error de indisponibilidad")
  void obtenerVistaRankingPeriodoSinDatosMuestraEstadoVacio() throws Exception {
    List<RankingExistenteDto> existentes = List.of(new RankingExistenteDto(2026, 11));
    when(rankingService.obtenerRankingsExistentes()).thenReturn(existentes);
    when(rankingService.obtenerRanking(eq(2020L), eq(1L), any())).thenReturn(Page.empty());

    mockMvc.perform(get("/rankings")
            .param("anio", "2020")
            .param("mes", "1")
            .session(sesionDe("ADMIN")))
        .andExpect(status().isOk())
        .andExpect(view().name("ranking/ranking"))
        .andExpect(model().attribute("servicioNoDisponible", false))
        .andExpect(content().string(containsString("No hay datos de ranking")))
        .andExpect(content().string(not(containsString(
            "El servicio de estadísticas y ranking no se encuentra disponible temporalmente"))));
  }

  @Test
  @DisplayName("Degradación: Cuando incentivos cae al listar existentes muestra alerta")
  void obtenerVistaRankingCuandoIncentivosCaidoMuestraAlerta() throws Exception {
    when(rankingService.obtenerRankingsExistentes())
        .thenThrow(new BackendNoDisponibleException("Incentivos caído"));

    mockMvc.perform(get("/rankings").session(sesionDe("ADMIN")))
        .andExpect(status().isOk())
        .andExpect(view().name("ranking/ranking"))
        .andExpect(model().attribute("servicioNoDisponible", true))
        .andExpect(model().attributeExists("errorServicio"))
        .andExpect(model().attribute("rankingsExistentes", List.of()))
        .andExpect(content().string(containsString(
            "El servicio de estadísticas y ranking no se encuentra disponible temporalmente")))
        .andExpect(content().string(not(containsString("Todavía no existe ningún ranking"))))
        .andExpect(content().string(containsString("disabled=\"disabled\"")));

    verify(rankingService).obtenerRankingsExistentes();
  }

  @Test
  @DisplayName("Degradación: Cuando incentivos falla al paginar el ranking muestra alerta")
  void obtenerVistaRankingCuandoFallaPaginacionMuestraAlerta() throws Exception {
    List<RankingExistenteDto> existentes = List.of(new RankingExistenteDto(2026, 11));
    when(rankingService.obtenerRankingsExistentes()).thenReturn(existentes);
    when(rankingService.obtenerRanking(eq(2026L), eq(11L), any()))
        .thenThrow(new BackendNoDisponibleException("Incentivos timeout"));

    mockMvc.perform(get("/rankings").session(sesionDe("ADMIN")))
        .andExpect(status().isOk())
        .andExpect(view().name("ranking/ranking"))
        .andExpect(model().attribute("servicioNoDisponible", true))
        .andExpect(model().attributeExists("errorServicio"))
        .andExpect(content().string(containsString(
            "El servicio de estadísticas y ranking no se encuentra disponible temporalmente")));

    verify(rankingService).obtenerRankingsExistentes();
    verify(rankingService).obtenerRanking(eq(2026L), eq(11L), any());
  }

  @Test
  @DisplayName("Seguridad: Un donante no puede acceder a /rankings")
  void obtenerVistaRankingComoDonanteRedirigeAForbidden() throws Exception {
    mockMvc.perform(get("/rankings").session(sesionDe("DONANTE")))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/forbidden"));
  }
}
