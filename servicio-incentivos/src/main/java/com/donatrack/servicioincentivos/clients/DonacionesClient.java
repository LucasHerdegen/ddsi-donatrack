package com.donatrack.servicioincentivos.clients;

import com.donatrack.servicioincentivos.dto.DonacionResponse;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class DonacionesClient {

  private final RestClient clienteDonaciones;

  public DonacionesClient(@Value("${donaciones.url}") String baseUrl) {
    this.clienteDonaciones = RestClient.builder().baseUrl(baseUrl).build();
  }

  public List<DonacionResponse> getHistorialDonante(Long donanteId) {
    return clienteDonaciones.get()
        .uri("/donantes/{id}/donaciones", donanteId)
        .retrieve()
        .body(new ParameterizedTypeReference<>() {});
  }
}
