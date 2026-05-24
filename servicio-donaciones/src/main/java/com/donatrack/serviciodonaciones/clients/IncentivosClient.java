package com.donatrack.serviciodonaciones.clients;

import com.donatrack.serviciodonaciones.dtos.clients.DonacionCreatedDto;
import com.donatrack.serviciodonaciones.dtos.clients.DonacionEntregadaDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;

@Component
public class IncentivosClient
{
  private final RestClient restClient;


  public IncentivosClient(@Value("${app.incentivos.url}") String apiUrl)
  {
    this.restClient = RestClient.builder().baseUrl(apiUrl).build();
  }

  public void notifyCreatedDonacion(Long donacionId, Long donanteId, String categoriaBienes, int cantidadItems,
                                    LocalDate fecha)
  {
    var dto = new DonacionCreatedDto(donacionId, donanteId, categoriaBienes, cantidadItems, fecha);

    restClient.post()
        .uri("/donaciones")
        .contentType(MediaType.APPLICATION_JSON)
        .body(dto)
        .retrieve()
        .toBodilessEntity();
  }

  public void notifyDonacionEntregada(Long donanteId, Long entidadBeneficiariaId, Long donacionId)
  {
    var dto = new DonacionEntregadaDto(donanteId, entidadBeneficiariaId);

    restClient.patch()
        .uri("/donaciones/" + donacionId + "/entregado")
        .contentType(MediaType.APPLICATION_JSON)
        .body(dto)
        .retrieve()
        .toBodilessEntity();
  }
}
