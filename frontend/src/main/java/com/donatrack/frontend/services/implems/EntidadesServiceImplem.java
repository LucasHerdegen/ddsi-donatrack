package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.api.donaciones.EntidadBeneficiariaDto;
import com.donatrack.frontend.services.EntidadesService;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class EntidadesServiceImplem implements EntidadesService {

  private static final ParameterizedTypeReference<List<EntidadBeneficiariaDto>> TIPO_LISTA_ENTIDADES =
      new ParameterizedTypeReference<>() {};

  private final RestClient restClient;

  public EntidadesServiceImplem(RestClient restClient) {
    this.restClient = restClient;
  }

  @Override
  public List<EntidadBeneficiariaDto> obtenerEntidades(String razonSocial) {
    List<EntidadBeneficiariaDto> entidades = restClient.get()
        .uri(uriBuilder -> {
          uriBuilder.path("/api/entidades-beneficiarias");
          if (razonSocial != null && !razonSocial.trim().isEmpty()) {
            uriBuilder.queryParam("razonSocial", razonSocial.trim());
          }
          return uriBuilder.build();
        })
        .retrieve()
        .body(TIPO_LISTA_ENTIDADES);

    return entidades != null ? entidades : List.of();
  }
}
