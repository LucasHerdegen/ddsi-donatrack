package com.donatrack.frontend.services;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.donatrack.frontend.dto.vistas.DonacionFiltroDto;
import com.donatrack.frontend.dto.vistas.PaginaDonacionesFiltradasDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.services.implems.DonacionesServiceImplem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.List;

public class DonacionesServiceTest {

  private DonacionesServiceImplem service;
  private MockRestServiceServer mockDonaciones;
  private MockRestServiceServer mockLogistica;

  @BeforeEach
  void setUp() {
    RestClient.Builder builderDonaciones = RestClient.builder().baseUrl("http://localhost:8081");
    mockDonaciones = MockRestServiceServer.bindTo(builderDonaciones).build();
    RestClient restClientDonaciones = builderDonaciones.build();

    RestClient.Builder builderLogistica = RestClient.builder().baseUrl("http://localhost:8082");
    mockLogistica = MockRestServiceServer.bindTo(builderLogistica).build();
    RestClient restClientLogistica = builderLogistica.build();

    service = new DonacionesServiceImplem(restClientDonaciones, restClientLogistica);
  }

  @Test
  @DisplayName("Happy Path: obtenerDonacionesFiltradas mapea todos los datos enriquecidos devueltos por el backend")
  void obtenerDonacionesFiltradasExitoso() {
    SesionUsuario sesion = new SesionUsuario(10L, "donante1", "ROLE_DONANTE", "token123");

    String jsonDonaciones = """
        {
          "content": [
            {
              "id": 1,
              "descripcion": "Cajas de leche",
              "estado": "EN_TRASLADO",
              "cantidadItems": 10,
              "fechaIngreso": "2026-10-01",
              "subcategoria": {
                "id": 10,
                "nombre": "No perecederos",
                "categoriaId": 1
              },
              "entidadBeneficiaria": {
                "id": 5,
                "razonSocial": "Comedor Comunitario",
                "ubicacion": {
                  "latitud": -34.60,
                  "longitud": -58.40,
                  "barrio": "Palermo"
                }
              },
              "bienes": [
                {
                  "descripcion": "Leche larga vida",
                  "foto": null,
                  "fechaVencimiento": "2026-12-01",
                  "cantidad": 10,
                  "magnitud": "LITROS",
                  "perecedero": true,
                  "esNuevo": true
                }
              ],
              "historialEstados": [
                {
                  "nombre": "EN_DEPOSITO",
                  "fecha": "2026-10-01T10:00:00"
                },
                {
                  "nombre": "EN_TRASLADO",
                  "fecha": "2026-10-02T12:00:00"
                }
              ],
              "fotos": [],
              "justificacion": null
            }
          ],
          "page": {
            "totalElements": 1,
            "totalPages": 1,
            "number": 0,
            "size": 10
          }
        }
        """;

    String jsonTelemetria = """
        {
          "donacionId": 1,
          "patente": "AB123CD",
          "latitud": -34.61,
          "longitud": -58.39,
          "estado": "EN_TRASLADO"
        }
        """;

    mockDonaciones.expect(requestTo(startsWith("http://localhost:8081/api/donaciones/segmentadas")))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(jsonDonaciones, MediaType.APPLICATION_JSON));

    mockLogistica.expect(requestTo("http://localhost:8082/api/telemetria/seguimiento/1"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(jsonTelemetria, MediaType.APPLICATION_JSON));

    List<DonacionFiltroDto> donaciones = service.obtenerDonacionesFiltradas(null, null, null, sesion);

    mockDonaciones.verify();
    mockLogistica.verify();

    assertNotNull(donaciones);
    assertEquals(1, donaciones.size());

    DonacionFiltroDto dto = donaciones.get(0);
    assertEquals(1L, dto.id());
    assertEquals("Cajas de leche", dto.descripcion());
    assertEquals("En traslado", dto.estado().nombre());
    assertEquals(LocalDate.of(2026, 10, 1), dto.fechaIngreso());
    assertEquals(10, dto.cantidadItems());
    assertNotNull(dto.subcategoria());
    assertEquals("No perecederos", dto.subcategoria().nombre());
    assertNotNull(dto.entidadBeneficiaria());
    assertEquals("Comedor Comunitario", dto.entidadBeneficiaria().razonSocial());
    assertEquals(1, dto.bienes().size());
    assertEquals("Leche larga vida", dto.bienes().get(0).descripcion());
    assertEquals(2, dto.historialEstados().size());
    assertNotNull(dto.camion());
    assertEquals("AB123CD", dto.camion().patente());
  }

  @Test
  @DisplayName("Happy Path: obtenerDonacionesFiltradasPaginadas solicita pagina y tamano validos y devuelve metadatos de paginacion")
  void obtenerDonacionesFiltradasPaginadasExitoso() {
    SesionUsuario sesion = new SesionUsuario(10L, "donante1", "ROLE_DONANTE", "token123");

    String jsonDonaciones = """
        {
          "content": [
            {
              "id": 21,
              "descripcion": "Frazadas de invierno",
              "estado": "ENTREGADO",
              "cantidadItems": 15,
              "fechaIngreso": "2026-10-05",
              "subcategoria": {
                "id": 12,
                "nombre": "Abrigo",
                "categoriaId": 2
              },
              "entidadBeneficiaria": {
                "id": 3,
                "razonSocial": "Hogar San Jose",
                "ubicacion": {
                  "latitud": -34.62,
                  "longitud": -58.42,
                  "barrio": "Caballito"
                }
              },
              "bienes": [],
              "historialEstados": [],
              "fotos": [],
              "justificacion": null
            }
          ],
          "totalPages": 3,
          "totalElements": 45,
          "number": 1,
          "size": 20
        }
        """;

    mockDonaciones.expect(requestTo(containsString("page=2&size=20")))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(jsonDonaciones, MediaType.APPLICATION_JSON));

    PaginaDonacionesFiltradasDto resultado = service.obtenerDonacionesFiltradasPaginadas(
        null, null, null, 2, 20, sesion);

    mockDonaciones.verify();
    mockLogistica.verify();

    assertNotNull(resultado);
    assertEquals(2, resultado.currentPage());
    assertEquals(3, resultado.totalPages());
    assertEquals(45L, resultado.totalElements());
    assertEquals(20, resultado.size());
    assertEquals(1, resultado.donaciones().size());
    assertEquals(21L, resultado.donaciones().get(0).id());
  }

  @Test
  @DisplayName("Edge Case: obtenerDonacionesFiltradasPaginadas normaliza tamano invalido a 10 y recorta pagina fuera de rango a totalPages")
  void obtenerDonacionesFiltradasPaginadasRecortaPaginaFueraDeRango() {
    SesionUsuario sesion = new SesionUsuario(10L, "donante1", "ROLE_DONANTE", "token123");

    String jsonPaginaFueraDeRango = """
        {
          "content": [],
          "totalPages": 2,
          "totalElements": 15,
          "number": 4,
          "size": 10
        }
        """;

    String jsonUltimaPaginaValida = """
        {
          "content": [
            {
              "id": 15,
              "descripcion": "Arroz y fideos",
              "estado": "EN_DEPOSITO",
              "cantidadItems": 8,
              "fechaIngreso": "2026-10-08",
              "subcategoria": null,
              "entidadBeneficiaria": null,
              "bienes": [],
              "historialEstados": [],
              "fotos": [],
              "justificacion": null
            }
          ],
          "totalPages": 2,
          "totalElements": 15,
          "number": 1,
          "size": 10
        }
        """;

    mockDonaciones.expect(requestTo(containsString("page=5&size=10")))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(jsonPaginaFueraDeRango, MediaType.APPLICATION_JSON));

    mockDonaciones.expect(requestTo(containsString("page=2&size=10")))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(jsonUltimaPaginaValida, MediaType.APPLICATION_JSON));

    PaginaDonacionesFiltradasDto resultado = service.obtenerDonacionesFiltradasPaginadas(
        null, null, null, 5, 99, sesion);

    mockDonaciones.verify();

    assertEquals(2, resultado.currentPage());
    assertEquals(2, resultado.totalPages());
    assertEquals(15L, resultado.totalElements());
    assertEquals(10, resultado.size());
    assertEquals(1, resultado.donaciones().size());
  }

  @Test
  @DisplayName("Failing Path: obtenerDonacionesFiltradas con sesion nula retorna lista vacia sin invocar servicios")
  void obtenerDonacionesFiltradasSesionNula() {
    List<DonacionFiltroDto> donaciones = service.obtenerDonacionesFiltradas(null, null, null, null);
    assertNotNull(donaciones);
    assertTrue(donaciones.isEmpty());
  }

  @Test
  @DisplayName("Failing Path: error 500 en servicio-donaciones lanza BackendNoDisponibleException")
  void obtenerDonacionesFiltradasErrorBackend() {
    SesionUsuario sesion = new SesionUsuario(10L, "donante1", "ROLE_DONANTE", "token123");

    mockDonaciones.expect(requestTo(startsWith("http://localhost:8081/api/donaciones/segmentadas")))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withServerError());

    assertThrows(BackendNoDisponibleException.class, () ->
        service.obtenerDonacionesFiltradas(null, null, null, sesion)
    );
    mockDonaciones.verify();
  }
}
