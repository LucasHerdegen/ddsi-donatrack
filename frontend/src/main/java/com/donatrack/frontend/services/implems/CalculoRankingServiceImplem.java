package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.services.CalculoRankingService;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class CalculoRankingServiceImplem implements CalculoRankingService {

  private final RestClient restClient;

  public CalculoRankingServiceImplem(RestClient restClient) {
    this.restClient = restClient;
  }

  @Override
  public void calcular(int anio, int mes) {
    try {
      this.restClient.post()
          .uri("/api/ranking/{anio}/{mes}/calcular", anio, mes)
          .retrieve()
          .toBodilessEntity();
    } catch (RestClientException e) {
      throw new BackendNoDisponibleException("No se pudo calcular el ranking: " + e.getMessage());
    }
  }
}
