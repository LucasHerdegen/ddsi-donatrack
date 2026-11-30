package com.donatrack.frontend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.donatrack.frontend.dto.api.incentivos.RankingQuery;
import com.donatrack.frontend.dto.vistas.DonanteRankingDto;
import com.donatrack.frontend.dto.vistas.RankingExistenteDto;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.services.implems.RankingServiceImplem;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class RankingServiceTest {

  private RankingServiceImplem service;
  private MockRestServiceServer mockServer;

  @BeforeEach
  void setUp() {
    RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:8082");
    mockServer = MockRestServiceServer.bindTo(builder).build();
    service = new RankingServiceImplem(builder.build());
  }

  @Test
  @DisplayName("Happy Path: obtenerRankingsExistentes retorna lista mapeada")
  void testObtenerRankingsExistentesExitoso() {
    String json = """
        [
          {"id": 1, "anio": 2026, "mes": 11}
        ]
        """;
    mockServer.expect(requestTo("http://localhost:8082/api/ranking/existentes"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

    List<RankingExistenteDto> lista = service.obtenerRankingsExistentes();
    assertNotNull(lista);
    assertEquals(1, lista.size());
    assertEquals(2026, lista.get(0).anio());
    assertEquals(11, lista.get(0).mes());
    mockServer.verify();
  }

  @Test
  @DisplayName("Failing Path: obtenerRankingsExistentes lanza BackendNoDisponibleException si backend falla")
  void testObtenerRankingsExistentesFallaBackend() {
    mockServer.expect(requestTo("http://localhost:8082/api/ranking/existentes"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withServerError());

    assertThrows(BackendNoDisponibleException.class, () -> service.obtenerRankingsExistentes());
    mockServer.verify();
  }

  @Test
  @DisplayName("Edge Path: obtenerRanking con parámetros nulos retorna Page.empty() sin llamar a red")
  void testObtenerRankingParametrosNulosRetornaVacio() {
    Page<DonanteRankingDto> pagina = service.obtenerRanking(null, null, new RankingQuery());
    assertNotNull(pagina);
    assertTrue(pagina.isEmpty());
  }

  @Test
  @DisplayName("Edge Path: obtenerRanking ante 404 de período sin ranking retorna Page.empty()")
  void testObtenerRankingPeriodoInexistente404RetornaVacio() {
    mockServer.expect(requestTo("http://localhost:8082/api/ranking/2020/1?page=1&size=6"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withStatus(HttpStatus.NOT_FOUND));

    RankingQuery query = RankingQuery.builder().page(1).size(6).build();
    Page<DonanteRankingDto> pagina = service.obtenerRanking(2020L, 1L, query);

    assertNotNull(pagina);
    assertTrue(pagina.isEmpty());
    mockServer.verify();
  }

  @Test
  @DisplayName("Failing Path: obtenerRanking lanza BackendNoDisponibleException ante error de red o 503")
  void testObtenerRankingFallaBackend() {
    mockServer.expect(requestTo("http://localhost:8082/api/ranking/2026/11?page=1&size=6"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withServerError());

    RankingQuery query = RankingQuery.builder().page(1).size(6).build();
    assertThrows(
        BackendNoDisponibleException.class,
        () -> service.obtenerRanking(2026L, 11L, query));
    mockServer.verify();
  }
}
