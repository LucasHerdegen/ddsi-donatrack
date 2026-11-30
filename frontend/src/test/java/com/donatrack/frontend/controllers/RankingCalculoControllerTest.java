package com.donatrack.frontend.controllers;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.services.CalculoRankingService;
import com.donatrack.frontend.services.implems.CalculoRankingServiceImplem;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.match.MockRestRequestMatchers;
import org.springframework.test.web.client.response.MockRestResponseCreators;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestClient;

@SpringBootTest
@AutoConfigureMockMvc
public class RankingCalculoControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private CalculoRankingService calculoRankingService;

  private MockHttpSession sesionDe(String rol) {
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(AuthController.ATRIBUTO_SESION, new SesionUsuario(1L, "admin", rol, "fake-token"));
    return session;
  }

  @Test
  @DisplayName("Happy Path: el admin calcula el ranking del mes en curso y vuelve a ese mes")
  void calcularComoAdmin() throws Exception {
    LocalDate hoy = LocalDate.now();

    mockMvc.perform(post("/rankings/calcular").session(sesionDe("ADMIN")))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/rankings?anio=" + hoy.getYear() + "&mes=" + hoy.getMonthValue()))
        .andExpect(flash().attributeExists("mensajeExito"));

    verify(calculoRankingService).calcular(hoy.getYear(), hoy.getMonthValue());
  }

  @Test
  @DisplayName("Degradación: si n8n no responde se avisa sin romper la pantalla")
  void calcularConN8nCaido() throws Exception {
    doThrow(new BackendNoDisponibleException("caído")).when(calculoRankingService).calcular(anyInt(), anyInt());

    mockMvc.perform(post("/rankings/calcular").session(sesionDe("ADMIN")))
        .andExpect(status().is3xxRedirection())
        .andExpect(flash().attributeExists("mensajeError"));
  }

  @Test
  @DisplayName("Seguridad: un donante no puede disparar el cálculo")
  void calcularComoDonante() throws Exception {
    mockMvc.perform(post("/rankings/calcular").session(sesionDe("DONANTE")))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/forbidden"));

    verify(calculoRankingService, never()).calcular(anyInt(), anyInt());
  }

  @Test
  @DisplayName("Integración Gateway: CalculoRankingServiceImplem invoca POST /api/ranking/{anio}/{mes}/calcular vía RestClient")
  void calculoRankingServiceLlamaAlGateway() {
    RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:8086");
    MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    server.expect(MockRestRequestMatchers.requestTo("http://localhost:8086/api/ranking/2026/11/calcular"))
        .andExpect(MockRestRequestMatchers.method(HttpMethod.POST))
        .andRespond(MockRestResponseCreators.withSuccess());

    new CalculoRankingServiceImplem(builder.build()).calcular(2026, 11);
    server.verify();
  }
}
