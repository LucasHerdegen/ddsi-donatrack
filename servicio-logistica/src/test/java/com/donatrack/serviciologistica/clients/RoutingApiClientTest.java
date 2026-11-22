package com.donatrack.serviciologistica.clients;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.donatrack.serviciologistica.dtos.rutas.PlanRouteRequest;
import com.donatrack.serviciologistica.dtos.rutas.PlanRouteResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
class RoutingApiClientTest {

  @Mock
  private RestTemplateBuilder restTemplateBuilder;

  @Mock
  private RestTemplate restTemplate;

  private RoutingApiClient client;

  @BeforeEach
  void setUp() {
    when(restTemplateBuilder.build()).thenReturn(restTemplate);
    client = new RoutingApiClient(
        restTemplateBuilder,
        "https://api-routing.example.com/",
        "mi_api_key_bearer"
    );
  }

  @Test
  @DisplayName("Happy Path: Envia solicitud con cabecera Authorization: Bearer y Content-Type JSON")
  void solicitarPlanificacionEnviaBearerToken() {
    PlanRouteRequest request = mock(PlanRouteRequest.class);
    PlanRouteResponse mockResponse = new PlanRouteResponse("req-123", "PENDING");

    @SuppressWarnings("unchecked")
    ArgumentCaptor<HttpEntity<PlanRouteRequest>> captor = ArgumentCaptor.forClass(HttpEntity.class);

    when(restTemplate.postForEntity(
        eq("https://api-routing.example.com/api/v1/plan-route"),
        captor.capture(),
        eq(PlanRouteResponse.class)
    )).thenReturn(ResponseEntity.ok(mockResponse));

    PlanRouteResponse response = client.solicitarPlanificacion(request);

    assertThat(response).isNotNull();
    assertThat(response.requestId()).isEqualTo("req-123");
    assertThat(response.status()).isEqualTo("PENDING");

    HttpEntity<PlanRouteRequest> sentEntity = captor.getValue();
    assertThat(sentEntity.getHeaders().getFirst(HttpHeaders.AUTHORIZATION))
        .isEqualTo("Bearer mi_api_key_bearer");
    assertThat(sentEntity.getHeaders().getContentType())
        .isEqualTo(MediaType.APPLICATION_JSON);
  }

  @Test
  @DisplayName("Failing Path: Lanza RuntimeException si la API externa responde con error HTTP")
  void solicitarPlanificacionLanzaExcepcionAnteErrorHttp() {
    PlanRouteRequest request = mock(PlanRouteRequest.class);

    when(restTemplate.postForEntity(
        anyString(),
        any(),
        eq(PlanRouteResponse.class)
    )).thenReturn(ResponseEntity.status(HttpStatus.BAD_REQUEST).build());

    assertThatThrownBy(() -> client.solicitarPlanificacion(request))
        .isInstanceOf(RuntimeException.class)
        .hasMessageContaining("Error en la API de Planificacion");
  }
}
