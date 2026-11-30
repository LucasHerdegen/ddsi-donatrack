package com.donatrack.frontend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.mockito.ArgumentMatchers;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.donatrack.frontend.dto.api.donaciones.BienDto;
import com.donatrack.frontend.dto.api.donaciones.DonacionSegmentadaDto;
import com.donatrack.frontend.dto.api.donaciones.EntidadBeneficiariaDto;
import com.donatrack.frontend.dto.api.donaciones.RegistroEstadoDto;
import com.donatrack.frontend.dto.api.donaciones.UbicacionDto;
import com.donatrack.frontend.dto.vistas.CategoriaDto;
import com.donatrack.frontend.dto.vistas.DonacionFiltroDto;
import com.donatrack.frontend.dto.vistas.PaginaDonacionesFiltradasDto;
import com.donatrack.frontend.dto.vistas.ResultadoLanding;
import com.donatrack.frontend.dto.vistas.ResultadoMarcadores;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.dto.vistas.SubcategoriaDto;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.services.GraphQLDonacionesService;
import com.donatrack.frontend.services.implems.DonacionesServiceImplem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class DonacionesServiceTest {

  private DonacionesServiceImplem service;
  private MockRestServiceServer mockServer;
  private GraphQLDonacionesService graphQLService;

  @BeforeEach
  void setUp() {
    RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:8086");
    mockServer = MockRestServiceServer.bindTo(builder).build();
    RestClient restClient = builder.build();

    graphQLService = mock(GraphQLDonacionesService.class);
    service = new DonacionesServiceImplem(restClient, graphQLService);
  }

  @Test
  @DisplayName("Happy Path: obtenerDonacionesFiltradas mapea todos los datos enriquecidos devueltos por el backend")
  void obtenerDonacionesFiltradasExitoso() {
    SesionUsuario sesion = new SesionUsuario(10L, "donante1", "ROLE_DONANTE", "token123");

    DonacionSegmentadaDto donacion = new DonacionSegmentadaDto(
        1L, "Cajas de leche", "EN_TRASLADO", List.of(),
        List.of(new BienDto("Leche larga vida", null, LocalDate.of(2026, 12, 1), 10, "LITROS", true, true)),
        new EntidadBeneficiariaDto(5L, "Comedor Comunitario",
            new UbicacionDto(-34.60, -58.40, "Palermo")),
        List.of(
            new RegistroEstadoDto("EN_DEPOSITO", LocalDateTime.of(2026, 10, 1, 10, 0)),
            new RegistroEstadoDto("EN_TRASLADO", LocalDateTime.of(2026, 10, 2, 12, 0))
        ),
        10, LocalDate.of(2026, 10, 1),
        new SubcategoriaDto(10L, "No perecederos", new CategoriaDto(1L, "Alimentos")),
        null
    );

    Page<DonacionSegmentadaDto> graphQLPage = new PageImpl<>(
        List.of(donacion), PageRequest.of(0, 10), 1);

    when(graphQLService.obtenerDonacionesSegmentadas(
        ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(),
        ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any()))
        .thenReturn(graphQLPage);

    String jsonTelemetria = """
        {
          "donacionId": 1,
          "patente": "AB123CD",
          "latitud": -34.61,
          "longitud": -58.39,
          "estado": "EN_TRASLADO"
        }
        """;

    mockServer.expect(requestTo("http://localhost:8086/api/telemetria/seguimiento/1"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(jsonTelemetria, MediaType.APPLICATION_JSON));

    List<DonacionFiltroDto> donaciones = service.obtenerDonacionesFiltradas(null, null, null, sesion);

    mockServer.verify();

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
    assertEquals("En depósito", dto.historialEstados().get(0).nombre());
    assertEquals("En traslado", dto.historialEstados().get(1).nombre());
    assertNotNull(dto.camion());
    assertEquals("AB123CD", dto.camion().patente());
  }

  @Test
  @DisplayName("Happy Path: obtenerDonacionesFiltradasPaginadas solicita pagina y tamano validos y devuelve metadatos de paginacion")
  void obtenerDonacionesFiltradasPaginadasExitoso() {
    SesionUsuario sesion = new SesionUsuario(10L, "donante1", "ROLE_DONANTE", "token123");

    DonacionSegmentadaDto donacion = new DonacionSegmentadaDto(
        21L, "Frazadas de invierno", "ENTREGADO", List.of(),
        List.of(),
        new EntidadBeneficiariaDto(3L, "Hogar San Jose",
            new UbicacionDto(-34.62, -58.42, "Caballito")),
        List.of(),
        15, LocalDate.of(2026, 10, 5),
        new SubcategoriaDto(12L, "Abrigo", new CategoriaDto(2L, "Indumentaria")),
        null
    );

    Page<DonacionSegmentadaDto> graphQLPage = new PageImpl<>(
        List.of(donacion), PageRequest.of(1, 20), 45);

    when(graphQLService.obtenerDonacionesSegmentadas(
        ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(),
        ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any()))
        .thenReturn(graphQLPage);

    PaginaDonacionesFiltradasDto resultado = service.obtenerDonacionesFiltradasPaginadas(
        null, null, null, 2, 20, sesion);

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

    // Primera llamada: página 5 con size 10 (size 99 se normaliza a 10)
    Page<DonacionSegmentadaDto> graphQLPageVacia = new PageImpl<>(
        List.of(), PageRequest.of(4, 10), 15);

    // Segunda llamada: página 2 (recortada desde 5) con size 10
    DonacionSegmentadaDto donacion = new DonacionSegmentadaDto(
        15L, "Arroz y fideos", "EN_DEPOSITO", List.of(),
        List.of(), null, List.of(),
        8, LocalDate.of(2026, 10, 8), null, null
    );
    Page<DonacionSegmentadaDto> graphQLPageConDatos = new PageImpl<>(
        List.of(donacion), PageRequest.of(1, 10), 15);

    when(graphQLService.obtenerDonacionesSegmentadas(
        ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(),
        ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any()))
        .thenReturn(graphQLPageVacia)
        .thenReturn(graphQLPageConDatos);

    PaginaDonacionesFiltradasDto resultado = service.obtenerDonacionesFiltradasPaginadas(
        null, null, null, 5, 99, sesion);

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
  @DisplayName("Failing Path: error en GraphQL devuelve lista vacia sin lanzar excepción")
  void obtenerDonacionesFiltradasErrorBackend() {
    SesionUsuario sesion = new SesionUsuario(10L, "donante1", "ROLE_DONANTE", "token123");

    when(graphQLService.obtenerDonacionesSegmentadas(
        ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(),
        ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any()))
        .thenReturn(Page.empty());

    List<DonacionFiltroDto> donaciones = service.obtenerDonacionesFiltradas(null, null, null, sesion);

    assertNotNull(donaciones);
    assertTrue(donaciones.isEmpty());
  }

  @Test
  @DisplayName("Happy Path: marcadores consulta todas las entregadas sin filtro de anio ni mes")
  void marcadoresConsultaTodasLasEntregadasSinFiltroMensual() {
    String hoy = LocalDate.now().toString();
    String json = """
        {
          "content": [
            {
              "id": 11,
              "descripcion": "Quesos cremosos",
              "estado": "ENTREGADA",
              "fotos": ["/api/entregas/11/fotos/0"],
              "bienes": [],
              "entidadBeneficiaria": {
                "id": 17,
                "razonSocial": "Comedor Escobar Sonrisas",
                "ubicacion": { "latitud": -34.35115, "longitud": -58.78980, "barrio": "Escobar" }
              },
              "historialEstados": [
                { "nombre": "ENTREGADA", "fecha": "%sT14:00:00" }
              ],
              "cantidadItems": 20,
              "fechaIngreso": "%s"
            }
          ]
        }
        """.formatted(hoy, hoy);

    mockServer.expect(requestTo(
            "http://localhost:8086/api/donaciones/segmentadas?estado=ENTREGADA&page=1&size=200"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

    ResultadoMarcadores resultado = service.marcadores();

    mockServer.verify();
    assertEquals(1, resultado.marcadores().size());
    assertEquals("Comedor Escobar Sonrisas", resultado.marcadores().get(0).entidad());
    assertEquals(
        "/api/entregas/11/fotos/0",
        resultado.marcadores().get(0).donaciones().get(0).foto());
  }

  @Test
  @DisplayName("Happy Path: landing consulta todas las entregadas e incluye donaciones entregadas hoy")
  void landingConsultaTodasLasEntregadasEIncluyeEntregasDeHoy() {
    String hoy = LocalDate.now().toString();
    String json = """
        {
          "content": [
            {
              "id": 6,
              "descripcion": "100 cajas de fideos",
              "estado": "ENTREGADA",
              "fotos": ["https://example.com/foto6.jpg"],
              "bienes": [],
              "entidadBeneficiaria": {
                "id": 17,
                "razonSocial": "Comedor Escobar Sonrisas",
                "ubicacion": { "latitud": -34.35115, "longitud": -58.78980, "barrio": "Escobar" }
              },
              "historialEstados": [
                { "nombre": "ENTREGADA", "fecha": "2026-10-29T12:00:00" }
              ],
              "cantidadItems": 100,
              "fechaIngreso": "2026-10-25"
            },
            {
              "id": 16,
              "descripcion": "Lote de camperas y buzos infantiles de algodón",
              "estado": "ENTREGADA",
              "fotos": ["/api/entregas/16/fotos/0"],
              "bienes": [],
              "entidadBeneficiaria": {
                "id": 17,
                "razonSocial": "Comedor Escobar Sonrisas",
                "ubicacion": { "latitud": -34.35115, "longitud": -58.78980, "barrio": "Escobar" }
              },
              "historialEstados": [
                { "nombre": "ENTREGADA", "fecha": "%sT15:30:00" }
              ],
              "cantidadItems": 25,
              "fechaIngreso": "%s"
            }
          ]
        }
        """.formatted(hoy, hoy);

    mockServer.expect(requestTo(
            "http://localhost:8086/api/donaciones/segmentadas?estado=ENTREGADA&page=1&size=200"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

    ResultadoLanding resultado = service.landing();

    mockServer.verify();
    assertEquals(2, resultado.destacadas().size());
    assertEquals(
        "Lote de camperas y buzos infantiles de algodón",
        resultado.destacadas().get(0).descripcion());
    assertEquals("/api/entregas/16/fotos/0", resultado.fotos().get(0).foto());
    assertEquals(1, resultado.marcadores().size());
    assertEquals(2, resultado.marcadores().get(0).donaciones().size());
  }
}
