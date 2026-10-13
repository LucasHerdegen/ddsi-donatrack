package com.donatrack.frontend.services;

import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.donatrack.frontend.dto.api.donaciones.EntidadBeneficiariaDto;
import com.donatrack.frontend.services.implems.EntidadesServiceImplem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

public class EntidadesServiceTest {

  private EntidadesServiceImplem service;
  private MockRestServiceServer mockServer;

  @BeforeEach
  void setUp() {
    RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:8081");
    mockServer = MockRestServiceServer.bindTo(builder).build();
    RestClient restClient = builder.build();
    service = new EntidadesServiceImplem(restClient);
  }

  @Test
  @DisplayName("Happy Path: obtenerEntidades con filtro mapea entidad y lista de necesidades")
  void obtenerEntidadesConFiltroExitoso() {
    String jsonResponse = """
        [
          {
            "id": 1,
            "razonSocial": "Comedor Los Bajitos",
            "ubicacion": {
              "latitud": -34.60,
              "longitud": -58.38,
              "barrio": "La Boca"
            },
            "necesidades": [
              {
                "id": 10,
                "nombre": "Leche en polvo",
                "descripcion": "Para meriendas",
                "cantidadSolicitada": 50,
                "cantidadRecibida": 20,
                "esRecurrente": true,
                "esUrgente": true,
                "fecha": "2026-10-01"
              }
            ]
          }
        ]
        """;

    mockServer.expect(requestTo("http://localhost:8081/api/entidades-beneficiarias?razonSocial=Comedor"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(jsonResponse, MediaType.APPLICATION_JSON));

    List<EntidadBeneficiariaDto> entidades = service.obtenerEntidades("Comedor");

    mockServer.verify();
    assertNotNull(entidades);
    assertEquals(1, entidades.size());

    EntidadBeneficiariaDto entidad = entidades.get(0);
    assertEquals(1L, entidad.id());
    assertEquals("Comedor Los Bajitos", entidad.razonSocial());
    assertNotNull(entidad.ubicacion());
    assertEquals("La Boca", entidad.ubicacion().barrio());
    assertNotNull(entidad.necesidades());
    assertEquals(1, entidad.necesidades().size());
    assertEquals("Leche en polvo", entidad.necesidades().get(0).nombre());
    assertTrue(entidad.necesidades().get(0).esUrgente());
    assertEquals(50, entidad.necesidades().get(0).cantidadSolicitada());
  }

  @Test
  @DisplayName("Happy Path: obtenerEntidades sin filtro llama al endpoint sin query param")
  void obtenerEntidadesSinFiltro() {
    String jsonResponse = "[]";

    mockServer.expect(requestTo("http://localhost:8081/api/entidades-beneficiarias"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(jsonResponse, MediaType.APPLICATION_JSON));

    List<EntidadBeneficiariaDto> entidades = service.obtenerEntidades(null);

    mockServer.verify();
    assertNotNull(entidades);
    assertTrue(entidades.isEmpty());
  }

  @Test
  @DisplayName("Failing Path: error 500 del backend lanza RestClientException")
  void obtenerEntidadesErrorBackend() {
    mockServer.expect(requestTo(startsWith("http://localhost:8081/api/entidades-beneficiarias")))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withServerError());

    assertThrows(RestClientException.class, () ->
        service.obtenerEntidades("Comedor")
    );
    mockServer.verify();
  }
}
