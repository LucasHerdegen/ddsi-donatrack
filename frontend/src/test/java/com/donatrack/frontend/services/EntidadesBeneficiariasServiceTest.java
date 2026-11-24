package com.donatrack.frontend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.donatrack.frontend.dto.api.donaciones.EntidadBeneficiariaDto;
import com.donatrack.frontend.dto.vistas.CoordenadasDto;
import com.donatrack.frontend.services.GraphQLDonacionesService;
import com.donatrack.frontend.services.implems.EntidadesBeneficiariasServiceImplem;
import java.util.Base64;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

class EntidadesBeneficiariasServiceTest {

  private EntidadesBeneficiariasServiceImplem service;
  private MockRestServiceServer mockServer;

  @BeforeEach
  void setUp() {
    RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:8081");
    mockServer = MockRestServiceServer.bindTo(builder).build();
    RestClient restClient = builder.build();
    NotificacionesService notificacionesService = mock(NotificacionesService.class);
    GraphQLDonacionesService graphQLService = mock(GraphQLDonacionesService.class);
    service = new EntidadesBeneficiariasServiceImplem(restClient, notificacionesService, graphQLService);
  }

  @Test
  @DisplayName("obtenerEntidad retorna los datos de la sede y ubicación")
  void testObtenerEntidadExitoso() {
    String jsonResponse = """
        {
          "id": 1,
          "razonSocial": "Comedor Escobar Sonrisas",
          "ubicacion": {
            "latitud": -34.35115,
            "longitud": -58.78980,
            "barrio": "Escobar"
          }
        }
        """;

    mockServer.expect(requestTo("http://localhost:8081/api/entidades-beneficiarias/1"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(jsonResponse, MediaType.APPLICATION_JSON));

    EntidadBeneficiariaDto entidad = service.obtenerEntidad(1L);

    assertNotNull(entidad);
    assertEquals(1L, entidad.id());
    assertEquals("Comedor Escobar Sonrisas", entidad.razonSocial());
    assertNotNull(entidad.ubicacion());
    assertEquals(-34.35115, entidad.ubicacion().latitud());
    assertEquals(-58.78980, entidad.ubicacion().longitud());
    assertEquals("Escobar", entidad.ubicacion().barrio());
    mockServer.verify();
  }

  @Test
  @DisplayName("obtenerEntidad maneja error del backend retornando null sin lanzar excepción")
  void testObtenerEntidadErrorRetornaNull() {
    mockServer.expect(requestTo("http://localhost:8081/api/entidades-beneficiarias/99"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withServerError());

    EntidadBeneficiariaDto entidad = service.obtenerEntidad(99L);
    assertNull(entidad);
    mockServer.verify();
  }

  @Test
  @DisplayName("obternerCoordenadas incluye donaciones EN_TRASLADO y En traslado, y excluye ENTREGADA")
  void testObtenerCoordenadasFiltraEnTrasladoCorrectamente() {
    String donacionesJson = """
        [
          {
            "id": 11,
            "descripcion": "20 quesos cremosos",
            "estado": "EN_TRASLADO",
            "fechaIngreso": "2026-11-04",
            "cantidadItems": 20
          },
          {
            "id": 12,
            "descripcion": "Kits higiene",
            "estado": "ENTREGADA",
            "fechaIngreso": "2026-11-04",
            "cantidadItems": 40
          },
          {
            "id": 16,
            "descripcion": "Camperas abrigo",
            "estado": "En traslado",
            "fechaIngreso": "2026-11-05",
            "cantidadItems": 25
          }
        ]
        """;

    String seguimiento11 = """
        {
          "entregaId": 11,
          "camionId": "6520a0000000000000000001",
          "patente": "AB 123 CD",
          "latitud": -34.40,
          "longitud": -58.70,
          "ultimaActualizacion": "2026-11-07T12:00:00"
        }
        """;

    String seguimiento16 = """
        {
          "entregaId": 16,
          "camionId": "6520a0000000000000000003",
          "patente": "IJ 789 KL",
          "latitud": -34.42,
          "longitud": -58.72,
          "ultimaActualizacion": "2026-11-07T12:05:00"
        }
        """;

    mockServer.expect(requestTo("http://localhost:8081/api/entidades-beneficiarias/1/donaciones"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(donacionesJson, MediaType.APPLICATION_JSON));

    mockServer.expect(requestTo("http://localhost:8081/api/telemetria/seguimiento/11"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(seguimiento11, MediaType.APPLICATION_JSON));

    mockServer.expect(requestTo("http://localhost:8081/api/telemetria/seguimiento/16"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(seguimiento16, MediaType.APPLICATION_JSON));

    List<CoordenadasDto> coords = service.obternerCoordenadas(1L);

    assertNotNull(coords);
    assertEquals(2, coords.size());
    assertEquals(11L, coords.get(0).id());
    assertEquals("AB 123 CD", coords.get(0).patente());
    assertEquals(16L, coords.get(1).id());
    assertEquals("IJ 789 KL", coords.get(1).patente());
    mockServer.verify();
  }

  @Test
  @DisplayName("confirmacionDeDonacion codifica fotos con prefijo Data URI MIME")
  void testConfirmacionDeDonacionCodificaDataUri() {
    byte[] contenido = new byte[] {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
    MockMultipartFile archivo = new MockMultipartFile(
        "fotos", "evidencia.png", "image/png", contenido);
    String esperado = "data:image/png;base64," + Base64.getEncoder().encodeToString(contenido);

    mockServer.expect(requestTo("http://localhost:8081/api/entregas/11/fotos"))
        .andExpect(method(HttpMethod.POST))
        .andExpect(content().json("{\"fotos\":[\"" + esperado + "\"]}"))
        .andRespond(withSuccess());

    service.confirmacionDeDonacion(11L, new MultipartFile[] {archivo});

    mockServer.verify();
  }

  @Test
  @DisplayName("Failing Path: confirmacionDeDonacion rechaza archivos no imagen o adulterados")
  void testConfirmacionDeDonacionRechazaArchivosInvalidos() {
    MockMultipartFile txtFile = new MockMultipartFile(
        "fotos", "nota.txt", "text/plain", "hola".getBytes());
    MockMultipartFile falsoPng = new MockMultipartFile(
        "fotos", "falso.png", "image/png", "esto no es un png".getBytes());
    byte[] grande = new byte[5 * 1024 * 1024 + 1];
    grande[0] = (byte) 0x89;
    grande[1] = 0x50;
    grande[2] = 0x4E;
    grande[3] = 0x47;
    MockMultipartFile gigante = new MockMultipartFile(
        "fotos", "grande.png", "image/png", grande);

    assertThrows(
        IllegalArgumentException.class,
        () -> service.confirmacionDeDonacion(16L, new MultipartFile[] {txtFile}));
    assertThrows(
        IllegalArgumentException.class,
        () -> service.confirmacionDeDonacion(16L, new MultipartFile[] {falsoPng}));
    assertThrows(
        IllegalArgumentException.class,
        () -> service.confirmacionDeDonacion(16L, new MultipartFile[] {gigante}));

    mockServer.verify();
  }

  @Test
  @DisplayName("Happy Path: reportarInconveniente envía motivo a POST /api/entregas/{id}/falla")
  void testReportarInconvenienteEnviaFalla() {
    mockServer.expect(requestTo("http://localhost:8081/api/entregas/16/falla"))
        .andExpect(method(HttpMethod.POST))
        .andExpect(content().json("{\"motivo\":\"Faltaban 5 cajas en el bulto\"}"))
        .andRespond(withSuccess());

    service.reportarInconveniente(16L, "  Faltaban 5 cajas en el bulto  ");

    mockServer.verify();
  }
}

