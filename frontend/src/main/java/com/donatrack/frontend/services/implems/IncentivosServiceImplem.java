package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.api.incentivos.CategoriaDonanteApiResponse;
import com.donatrack.frontend.dto.api.incentivos.InsigniaApiResponse;
import com.donatrack.frontend.dto.api.incentivos.InsigniaVisibilidadApiResponse;
import com.donatrack.frontend.dto.api.incentivos.MisionApiResponse;
import com.donatrack.frontend.dto.vistas.CategoriaDonanteDto;
import com.donatrack.frontend.dto.vistas.InsigniaDto;
import com.donatrack.frontend.dto.vistas.MisionDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.services.IncentivosService;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class IncentivosServiceImplem implements IncentivosService {

  private final RestClient restClient;

  public IncentivosServiceImplem(RestClient restClient) {
    this.restClient = restClient;
  }

  @Override
  public List<CategoriaDonanteDto> obtenerCategorias(SesionUsuario sesion) {
    try {
      CategoriaDonanteApiResponse[] response = restClient.get()
          .uri("/api/donantes/" + sesion.id() + "/categoria")
          .header(HttpHeaders.AUTHORIZATION, "Bearer " + sesion.token())
          .retrieve()
          .body(CategoriaDonanteApiResponse[].class);
      return response != null ? Arrays.stream(response)
          .map(r -> new CategoriaDonanteDto(
              r.nombre(),
              obtenerDescripcionCategoria(r.nombre()),
              r.actual(),
              r.alcanzada() || r.actual()))
          .toList() : List.of();
    } catch (RestClientException e) {
      throw new BackendNoDisponibleException("No se pudieron cargar las categorías: " + e.getMessage());
    }
  }

  private String obtenerDescripcionCategoria(String nombre) {
    if (nombre == null) {
      return "Para donantes comprometidos con nuestra comunidad.";
    }
    return switch (nombre.trim().toLowerCase(Locale.ROOT)) {
      case "colaborador" ->
          "Para aquellos que inician su compromiso y realizan donaciones de forma constante.";
      case "transformador" ->
          "Para donantes con un impacto extraordinario y trayectoria constante en la comunidad.";
      default -> "Para donantes activos que brindan soporte continuo a las entidades.";
    };
  }

  @Override
  public List<MisionDto> obtenerMisiones(SesionUsuario sesion) {
    try {
      MisionApiResponse response = restClient.get()
          .uri("/api/donantes/" + sesion.id() + "/mision")
          .header(HttpHeaders.AUTHORIZATION, "Bearer " + sesion.token())
          .retrieve()
          .body(MisionApiResponse.class);
      return response != null ? List.of(new MisionDto(
          response.nombre(),
          response.descripcion(),
          response.cantidadCompletada(),
          response.cantidadTotal(),
          response.cantidadCompletada() >= response.cantidadTotal()
      )) : List.of();
    } catch (HttpClientErrorException.NotFound e) {
      return List.of();
    } catch (RestClientException e) {
      throw new BackendNoDisponibleException("No se pudieron cargar las misiones: " + e.getMessage());
    }
  }

  @Override
  public List<InsigniaDto> obtenerInsignias(SesionUsuario sesion) {
    try {
      InsigniaApiResponse[] response = restClient.get()
          .uri("/api/donantes/" + sesion.id() + "/insignias")
          .header(HttpHeaders.AUTHORIZATION, "Bearer " + sesion.token())
          .retrieve()
          .body(InsigniaApiResponse[].class);
      return response != null ? Arrays.stream(response)
          .map(r -> new InsigniaDto(
              r.nombre(),
              r.descripcion(),
              r.foto(),
              true,
              r.fecha(),
              r.urlPublicacion()))
          .toList() : List.of();
    } catch (RestClientException e) {
      throw new BackendNoDisponibleException("No se pudieron cargar las insignias: " + e.getMessage());
    }
  }

  @Override
  public Optional<Boolean> obtenerVisibilidadInsignias(SesionUsuario sesion) {
    try {
      InsigniaVisibilidadApiResponse response = restClient.get()
          .uri("/api/donantes/" + sesion.id() + "/insignias/visibilidad")
          .header(HttpHeaders.AUTHORIZATION, "Bearer " + sesion.token())
          .retrieve()
          .body(InsigniaVisibilidadApiResponse.class);
      return response != null ? Optional.of(response.visible()) : Optional.empty();
    } catch (RestClientException e) {
      return Optional.empty();
    }
  }

  @Override
  public void actualizarVisibilidadInsignias(SesionUsuario sesion, boolean visible) {
    try {
      restClient.patch()
          .uri("/api/donantes/" + sesion.id() + "/insignias/visibilidad")
          .header(HttpHeaders.AUTHORIZATION, "Bearer " + sesion.token())
          .contentType(MediaType.APPLICATION_JSON)
          .body(Map.of("visible", visible))
          .retrieve()
          .toBodilessEntity();
    } catch (RestClientException e) {
      throw new BackendNoDisponibleException(
          "No se pudo actualizar la visibilidad de insignias: " + e.getMessage());
    }
  }
}
