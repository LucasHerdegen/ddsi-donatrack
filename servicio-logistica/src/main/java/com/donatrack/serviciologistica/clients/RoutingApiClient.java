package com.donatrack.serviciologistica.clients;

import com.donatrack.serviciologistica.dtos.rutas.PlanRouteRequest;
import com.donatrack.serviciologistica.dtos.rutas.PlanRouteResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class RoutingApiClient {

  private final RestTemplate restTemplate;
  private final String apiUrl;
  private final String apiKey;

  public RoutingApiClient(
      RestTemplateBuilder restTemplateBuilder,
      @Value("${routing.api.url}") String apiUrl,
      @Value("${route-generator.api-key}") String apiKey) {
    this.restTemplate = restTemplateBuilder.build();
    this.apiUrl = apiUrl;
    this.apiKey = apiKey;
  }

  public PlanRouteResponse solicitarPlanificacion(PlanRouteRequest request) {
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    headers.setBearerAuth(apiKey);

    HttpEntity<PlanRouteRequest> entity = new HttpEntity<>(request, headers);

    String url = apiUrl.endsWith("/") ? apiUrl + "api/v1/plan-route" : apiUrl + "/api/v1/plan-route";
    ResponseEntity<PlanRouteResponse> response = restTemplate.postForEntity(
        url,
        entity,
        PlanRouteResponse.class
    );

    if (response.getStatusCode().is2xxSuccessful()) {
      return response.getBody();
    } else {
      throw new RuntimeException("Error en la API de Planificacion " + response.getStatusCode());
    }
  }
}
