package com.donatrack.frontend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.donatrack.frontend.dto.api.donaciones.DonanteQuery;
import com.donatrack.frontend.dto.api.donaciones.PaginaDeDonantes;
import com.donatrack.frontend.dto.vistas.DonanteDto;
import com.donatrack.frontend.services.implems.DonanteServiceImplem;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class DonanteServiceTest {

  private DonanteServiceImplem service;
  private MockRestServiceServer mockServer;
  private GraphQLDonacionesService graphQLService;

  @BeforeEach
  void setUp() {
    RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:8081");
    mockServer = MockRestServiceServer.bindTo(builder).build();
    RestClient restClient = builder.build();
    graphQLService = mock(GraphQLDonacionesService.class);
    service = new DonanteServiceImplem(restClient, graphQLService);
  }

  @Test
  @DisplayName("obtenerDontantes() exitoso vía REST tras fallo de GraphQL devuelve pagina")
  void obtenerDontantesExitosoRetornaPagina() {
    when(graphQLService.obtenerDonantes(any(), any(), any(), any(), anyInt(), anyInt()))
        .thenThrow(new RuntimeException("GraphQL caído"));

    String jsonResponse = """
        {
          "content": [
            {
              "id": 1,
              "nombre": "Juan",
              "apellido": "Perez",
              "tipoDonante": "PERSONA"
            }
          ],
          "totalPages": 1,
          "totalElements": 1,
          "size": 6,
          "number": 1
        }
        """;

    mockServer.expect(requestTo("http://localhost:8081/api/donantes?page=1&size=6"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(jsonResponse, MediaType.APPLICATION_JSON));

    PaginaDeDonantes resultado = service.obtenerDontantes(new DonanteQuery());
    assertNotNull(resultado);
    assertEquals(1, resultado.content().size());
    assertEquals("Juan", resultado.content().getFirst().nombre());
  }

  @Test
  @DisplayName("obtenerDontantes() retorna página vacía si GraphQL y REST fallan")
  void obtenerDontantesFallaRetornaPaginaVacia() {
    when(graphQLService.obtenerDonantes(any(), any(), any(), any(), anyInt(), anyInt()))
        .thenThrow(new RuntimeException("GraphQL caído"));

    mockServer.expect(requestTo("http://localhost:8081/api/donantes?page=1&size=6"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withServerError());

    PaginaDeDonantes resultado = service.obtenerDontantes(new DonanteQuery());
    assertNotNull(resultado);
    assertTrue(resultado.content().isEmpty());
    assertEquals(1, resultado.totalPages());
    assertEquals(0, resultado.totalElements());
    mockServer.verify();
  }

  @Test
  @DisplayName("obtenerDonantePorId() exitoso vía REST tras fallo de GraphQL devuelve donante")
  void obtenerDonantePorIdExitosoRetornaDonante() {
    when(graphQLService.obtenerDonantePorId(any()))
        .thenThrow(new RuntimeException("GraphQL caído"));

    String jsonResponse = """
        {
          "id": 10,
          "nombre": "Maria",
          "apellido": "Gomez",
          "tipoDonante": "PERSONA"
        }
        """;

    mockServer.expect(requestTo("http://localhost:8081/api/donantes/10"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(jsonResponse, MediaType.APPLICATION_JSON));

    DonanteDto donante = service.obtenerDonantePorId(10L);
    assertNotNull(donante);
    assertEquals(10L, donante.id());
    assertEquals("Maria", donante.nombre());
  }

  @Test
  @DisplayName("obtenerDonantePorId() con 404 Not Found retorna null")
  void obtenerDonantePorId404RetornaNull() {
    when(graphQLService.obtenerDonantePorId(any()))
        .thenThrow(new RuntimeException("GraphQL caído"));

    mockServer.expect(requestTo("http://localhost:8081/api/donantes/999"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withResourceNotFound());

    DonanteDto donante = service.obtenerDonantePorId(999L);
    assertNull(donante);
  }

  @Test
  @DisplayName("obtenerDonantePorId() con 500 retorna null")
  void obtenerDonantePorIdFallaRetornaNull() {
    when(graphQLService.obtenerDonantePorId(any()))
        .thenThrow(new RuntimeException("GraphQL caído"));

    mockServer.expect(requestTo("http://localhost:8081/api/donantes/10"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withServerError());

    DonanteDto donante = service.obtenerDonantePorId(10L);
    assertNull(donante);
    mockServer.verify();
  }

  @Test
  @DisplayName("obtenerMiPerfil() reintenta una vez ante 503 y devuelve perfil en segundo intento")
  void obtenerMiPerfilReintentaAnte503YDevuelvePerfil() {
    String jsonResponse = """
        {
          "id": 90026,
          "nombre": "Ana",
          "apellido": "Silva",
          "tipoDonante": "PERSONA"
        }
        """;

    mockServer.expect(requestTo("http://localhost:8081/api/donantes/me"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));
    mockServer.expect(requestTo("http://localhost:8081/api/donantes/me"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(jsonResponse, MediaType.APPLICATION_JSON));

    Optional<DonanteDto> perfil = service.obtenerMiPerfil();
    assertTrue(perfil.isPresent());
    assertEquals("Ana", perfil.get().nombre());
    assertEquals("Silva", perfil.get().apellido());
    mockServer.verify();
  }

  @Test
  @DisplayName("obtenerMiPerfil() no reintenta ante 404 Not Found y devuelve vacío")
  void obtenerMiPerfilNoReintentaAnte404YDevuelveVacio() {
    mockServer.expect(requestTo("http://localhost:8081/api/donantes/me"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withResourceNotFound());

    Optional<DonanteDto> perfil = service.obtenerMiPerfil();
    assertFalse(perfil.isPresent());
    mockServer.verify();
  }

  @Test
  @DisplayName("obtenerMiPerfil() devuelve vacío cuando ambos intentos responden 503")
  void obtenerMiPerfilDevuelveVacioSiPersiste503() {
    mockServer.expect(requestTo("http://localhost:8081/api/donantes/me"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));
    mockServer.expect(requestTo("http://localhost:8081/api/donantes/me"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

    Optional<DonanteDto> perfil = service.obtenerMiPerfil();
    assertFalse(perfil.isPresent());
    mockServer.verify();
  }
}
