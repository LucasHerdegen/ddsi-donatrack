package com.donatrack.frontend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.donatrack.frontend.config.GraphQLClientConfig;
import com.donatrack.frontend.dto.vistas.NecesidadDto;
import com.donatrack.frontend.dto.vistas.RankingNecesidadesDto;
import com.donatrack.frontend.services.implems.GraphQLDonacionesServiceImplem;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@ExtendWith(MockitoExtension.class)
class GraphQLDonacionesServiceTest {

  @Mock
  private WebClient webClient;
  @Mock
  private WebClient.RequestBodyUriSpec requestBodyUriSpec;
  @Mock
  private WebClient.RequestBodySpec requestBodySpec;
  @Mock
  private WebClient.RequestHeadersSpec requestHeadersSpec;
  @Mock
  private WebClient.ResponseSpec responseSpec;

  private ObjectMapper objectMapper;
  private GraphQLDonacionesServiceImplem service;

  @BeforeEach
  void setUp() {
    objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    service = new GraphQLDonacionesServiceImplem(webClient, objectMapper);
  }

  @Test
  @DisplayName("obtenerNecesidadesPorEntidad con filtros nulos deserializa NecesidadDto")
  void testObtenerNecesidadesPorEntidadConFiltrosNulos() {
    when(webClient.post()).thenReturn(requestBodyUriSpec);
    when(requestBodyUriSpec.uri("/graphql")).thenReturn(requestBodySpec);
    when(requestBodySpec.bodyValue(any())).thenReturn(requestHeadersSpec);
    when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);

    Map<String, Object> necesidadMap = Map.of(
        "id", 1,
        "nombre", "Fideos",
        "descripcion", "Para comedor",
        "cantidadSolicitada", 50,
        "cantidadRecibida", 10,
        "esUrgente", true,
        "esRecurrente", false,
        "fechaCreacion", "2026-11-15",
        "subCategoria", Map.of(
            "id", 10,
            "nombre", "No perecederos",
            "categoria", Map.of("id", 1, "nombre", "Alimentos")));

    Map<String, Object> data = Map.of("necesidadesPorEntidad", List.of(necesidadMap));
    GraphQLClientConfig.GraphQLResponse graphQLResponse =
        new GraphQLClientConfig.GraphQLResponse(data, null);
    when(responseSpec.bodyToMono(GraphQLClientConfig.GraphQLResponse.class))
        .thenReturn(Mono.just(graphQLResponse));

    List<NecesidadDto> resultado = service.obtenerNecesidadesPorEntidad(1L, null, null);

    assertNotNull(resultado);
    assertEquals(1, resultado.size());
    NecesidadDto dto = resultado.get(0);
    assertEquals(1L, dto.id());
    assertEquals("Fideos", dto.nombre());
    assertTrue(dto.esUrgente());
    assertEquals(50, dto.cantidadSolicitada());
    assertNotNull(dto.subCategoria());
    assertEquals("No perecederos", dto.subCategoria().nombre());
  }

  @Test
  @DisplayName("obtenerRankingsPorDonacion mapea algoritmo, consenso, puntaje y entidad")
  void testObtenerRankingsPorDonacionConCamposExtendidos() {
    when(webClient.post()).thenReturn(requestBodyUriSpec);
    when(requestBodyUriSpec.uri("/graphql")).thenReturn(requestBodySpec);
    when(requestBodySpec.bodyValue(any())).thenReturn(requestHeadersSpec);
    when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);

    Map<String, Object> necesidadItem = new HashMap<>();
    necesidadItem.put("id", 5L);
    necesidadItem.put("nombre", "Sillas ergonómicas");
    necesidadItem.put("descripcion", "Sillas taller");
    necesidadItem.put("motivo", "Ampliación");
    necesidadItem.put("cantidadSolicitada", 10);
    necesidadItem.put("cantidadRecibida", 0);
    necesidadItem.put("cantidadRestante", 10);
    necesidadItem.put("porcentajeCobertura", 0);
    necesidadItem.put("esUrgente", true);
    necesidadItem.put("esRecurrente", false);
    necesidadItem.put("entidadBeneficiariaId", 17L);
    necesidadItem.put("entidadBeneficiariaNombre", "Comedor Escobar Sonrisas");
    necesidadItem.put("posicion", 1);
    necesidadItem.put("puntaje", 0.91);
    necesidadItem.put("detallePuntaje", "Similitud 92% · Ajuste volumen 100%");
    necesidadItem.put("enConsenso", true);
    necesidadItem.put("subCategoria", Map.of(
        "id", 30,
        "nombre", "Sillas",
        "unidadMedida", "unidades",
        "categoria", Map.of("id", 3, "nombre", "Mobiliario")));

    Map<String, Object> rankingMap = Map.of(
        "id", 100L,
        "tipoAlgoritmo", "COINCIDENCIAS",
        "nombreAlgoritmo", "Coincidencias Top 10 (Consenso)",
        "descripcionAlgoritmo", "Presentes en ambos algoritmos",
        "fechaCalculo", "2026-11-22T12:00:00",
        "necesidades", List.of(necesidadItem));

    Map<String, Object> data = Map.of("rankingsPorDonacion", List.of(rankingMap));
    GraphQLClientConfig.GraphQLResponse graphQLResponse =
        new GraphQLClientConfig.GraphQLResponse(data, null);
    when(responseSpec.bodyToMono(GraphQLClientConfig.GraphQLResponse.class))
        .thenReturn(Mono.just(graphQLResponse));

    List<RankingNecesidadesDto> resultado = service.obtenerRankingsPorDonacion(2L);

    assertEquals(1, resultado.size());
    assertEquals("COINCIDENCIAS", resultado.get(0).tipoAlgoritmo());
    assertEquals("Coincidencias Top 10 (Consenso)", resultado.get(0).nombreAlgoritmo());
    assertEquals(1, resultado.get(0).necesidades().size());
    assertEquals(
        "Comedor Escobar Sonrisas",
        resultado.get(0).necesidades().get(0).entidadBeneficiariaNombre());
    assertEquals(0.91, resultado.get(0).necesidades().get(0).puntaje());
    assertTrue(resultado.get(0).necesidades().get(0).esConsenso());
  }
}
