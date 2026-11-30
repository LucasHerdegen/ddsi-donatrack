package com.donatrack.frontend.services;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withAccepted;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

import com.donatrack.frontend.services.implems.DonacionServiceImplem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException.Conflict;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

class DonacionServiceImplemTest {

  private DonacionServiceImplem donacionService;
  private MockRestServiceServer mockServer;

  @BeforeEach
  void setUp() {
    RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:8086");
    mockServer = MockRestServiceServer.bindTo(builder).build();
    donacionService = new DonacionServiceImplem(builder.build());
  }

  @Test
  @DisplayName("Happy Path: ejecutarAsignacion envía POST /api/rankings/ejecucion y acepta 202")
  void ejecutarAsignacion_Acepta202SinExcepcion() {
    mockServer.expect(requestTo("http://localhost:8086/api/rankings/ejecucion"))
        .andExpect(method(HttpMethod.POST))
        .andRespond(withAccepted()
            .contentType(MediaType.APPLICATION_JSON)
            .body("{\"mensaje\":\"Solicitud aceptada\",\"estado\":\"ACEPTADA\"}"));

    assertDoesNotThrow(() -> donacionService.ejecutarAsignacion());
    mockServer.verify();
  }

  @Test
  @DisplayName("Failing Path: ejecutarAsignacion propaga Conflict 409 si ya hay ejecución en curso")
  void ejecutarAsignacion_CuandoYaEstaEjecutando_LanzaConflict() {
    mockServer.expect(requestTo("http://localhost:8086/api/rankings/ejecucion"))
        .andExpect(method(HttpMethod.POST))
        .andRespond(withStatus(HttpStatus.CONFLICT)
            .contentType(MediaType.APPLICATION_JSON)
            .body("{\"mensaje\":\"Ya se encuentra una instancia en ejecución\",\"estado\":\"EN_EJECUCION\"}"));

    assertThrows(Conflict.class, () -> donacionService.ejecutarAsignacion());
    mockServer.verify();
  }

  @Test
  @DisplayName("Failing Path: ejecutarAsignacion propaga error HTTP si backend responde 503")
  void ejecutarAsignacion_CuandoBackendFalla_LanzaExcepcion() {
    mockServer.expect(requestTo("http://localhost:8086/api/rankings/ejecucion"))
        .andExpect(method(HttpMethod.POST))
        .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

    assertThrows(HttpServerErrorException.class, () -> donacionService.ejecutarAsignacion());
    mockServer.verify();
  }
}
