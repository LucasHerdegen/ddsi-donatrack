package com.donatrack.frontend.services;

import com.donatrack.frontend.config.GraphQLClientConfig;
import com.donatrack.frontend.dto.vistas.NecesidadDto;
import com.donatrack.frontend.services.implems.GraphQLDonacionesServiceImplem;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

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
        objectMapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        service = new GraphQLDonacionesServiceImplem(webClient, objectMapper);
    }

    @Test
    @DisplayName("obtenerNecesidadesPorEntidad con filtros nulos no lanza NullPointerException y deserializa NecesidadDto")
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
                        "categoria", Map.of("id", 1, "nombre", "Alimentos")
                )
        );

        Map<String, Object> data = Map.of("necesidadesPorEntidad", List.of(necesidadMap));
        GraphQLClientConfig.GraphQLResponse graphQLResponse = new GraphQLClientConfig.GraphQLResponse(data, null);
        when(responseSpec.bodyToMono(GraphQLClientConfig.GraphQLResponse.class)).thenReturn(Mono.just(graphQLResponse));

        // Debe ejecutarse sin lanzar NullPointerException por filtros null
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
}
