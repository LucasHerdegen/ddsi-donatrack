package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.vistas.CategoriaDonanteDto;
import com.donatrack.frontend.dto.vistas.InsigniaDto;
import com.donatrack.frontend.dto.vistas.MisionDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.services.IncentivosService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Arrays;

@Service
public class IncentivosServiceImplem implements IncentivosService {

  private final RestClient restClient;

  public IncentivosServiceImplem(@Qualifier("restClientIncentivos") RestClient restClient) {
    this.restClient = restClient;
  }

  @Override
  public List<CategoriaDonanteDto> obtenerCategorias(SesionUsuario sesion) {
    try {
      com.donatrack.frontend.dto.api.incentivos.CategoriaDonanteApiResponse[] response = restClient.get()
          .uri("/api/donantes/" + sesion.id() + "/categoria")
          .header(HttpHeaders.AUTHORIZATION, "Bearer " + sesion.token())
          .retrieve()
          .body(com.donatrack.frontend.dto.api.incentivos.CategoriaDonanteApiResponse[].class);
      return response != null ? Arrays.stream(response)
          .map(r -> new CategoriaDonanteDto(r.nombre(), r.actual() ? "Categoría Actual" : "Para aquellos que realizan donaciones de forma constante."))
          .toList() : List.of();
    } catch (RestClientException e) {
      return List.of();
    }
  }

  @Override
  public List<MisionDto> obtenerMisiones(SesionUsuario sesion) {
    try {
      com.donatrack.frontend.dto.api.incentivos.MisionApiResponse response = restClient.get()
          .uri("/api/donantes/" + sesion.id() + "/mision")
          .header(HttpHeaders.AUTHORIZATION, "Bearer " + sesion.token())
          .retrieve()
          .body(com.donatrack.frontend.dto.api.incentivos.MisionApiResponse.class);
      return response != null ? List.of(new MisionDto(
          response.nombre(),
          response.descripcion(),
          response.cantisdadCompletada(),
          response.cantidadTotal(),
          response.cantisdadCompletada() >= response.cantidadTotal()
      )) : List.of();
    } catch (RestClientException e) {
      return List.of();
    }
  }

  @Override
  public List<InsigniaDto> obtenerInsignias(SesionUsuario sesion) {
    try {
      com.donatrack.frontend.dto.api.incentivos.InsigniaApiResponse[] response = restClient.get()
          .uri("/api/donantes/" + sesion.id() + "/insignias")
          .header(HttpHeaders.AUTHORIZATION, "Bearer " + sesion.token())
          .retrieve()
          .body(com.donatrack.frontend.dto.api.incentivos.InsigniaApiResponse[].class);
      return response != null ? Arrays.stream(response)
          .map(r -> new InsigniaDto(r.nombre(), r.foto(), true))
          .toList() : List.of();
    } catch (RestClientException e) {
      return List.of();
    }
  }
}
