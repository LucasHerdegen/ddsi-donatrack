package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.api.donaciones.EntidadBeneficiariaDto;
import com.donatrack.frontend.dto.vistas.EntidadBeneficiariaVistaDto;
import com.donatrack.frontend.services.EntidadesService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.util.List;
import com.donatrack.frontend.mocks.DatosDeEjemplo;
import org.springframework.web.client.RestClient;

@Service
public class EntidadesServiceImplem implements EntidadesService {

  private final RestClient restClient;

  public EntidadesServiceImplem(@Qualifier("restClientDonaciones") RestClient restClient) {
    this.restClient = restClient;
  }

  @Override
  public List<EntidadBeneficiariaDto> obtenerEntidades(String razonSocial) {
    return restClient.get()
        .uri(uriBuilder -> {
            uriBuilder.path("/api/entidades-beneficiarias");
            if (razonSocial != null && !razonSocial.trim().isEmpty()) {
                uriBuilder.queryParam("razonSocial", razonSocial);
            }
            return uriBuilder.build();
        })
        .retrieve()
        .body(new ParameterizedTypeReference<List<EntidadBeneficiariaDto>>() {});
  }
}
