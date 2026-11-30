package com.donatrack.frontend.controllers;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.frontend.dto.vistas.MetricasDonanteDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.services.DonanteService;
import com.donatrack.frontend.services.NotificacionesService;
import java.util.Map;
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
public class MiImpactoControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private DonanteService donanteService;

  @MockitoBean
  private NotificacionesService notificacionesService;

  private MockHttpSession sesionDe(Long id, String rol) {
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(AuthController.ATRIBUTO_SESION, new SesionUsuario(id, "valentina.garcia", rol, "fake-token"));
    return session;
  }

  @Test
  @DisplayName("Happy Path: GET /mi-impacto muestra las métricas del donante de la sesión")
  void miImpactoConMetricas() throws Exception {
    when(donanteService.buscarMetricasDeDonante(7L)).thenReturn(Optional.of(
        new MetricasDonanteDto(3L, 2L, 4, Map.of("2026-08", 1L, "2026-10", 2L))));

    mockMvc.perform(get("/mi-impacto").session(sesionDe(7L, "DONANTE")))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Mi impacto")))
        .andExpect(content().string(containsString("Organizaciones asistidas")))
        .andExpect(content().string(containsString("donacionesChart")))
        .andExpect(content().string(not(containsString("no están disponibles"))));

    verify(donanteService).buscarMetricasDeDonante(7L);
  }

  @Test
  @DisplayName("Degradación: si incentivos no responde, se avisa en vez de mostrar ceros")
  void miImpactoSinIncentivos() throws Exception {
    when(donanteService.buscarMetricasDeDonante(7L)).thenReturn(Optional.empty());

    mockMvc.perform(get("/mi-impacto").session(sesionDe(7L, "DONANTE")))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("no están disponibles")))
        .andExpect(content().string(not(containsString("donacionesChart"))));
  }

  @Test
  @DisplayName("Edge Case: sin sesión redirige a /login")
  void miImpactoSinSesion() throws Exception {
    mockMvc.perform(get("/mi-impacto"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"));
  }

  @Test
  @DisplayName("Edge Case: un administrador no tiene panel de impacto propio")
  void miImpactoComoAdmin() throws Exception {
    mockMvc.perform(get("/mi-impacto").session(sesionDe(1L, "ADMIN")))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/forbidden"));

    verify(donanteService, never()).buscarMetricasDeDonante(anyLong());
  }
}
