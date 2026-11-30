package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.api.logistica.CamionQuery;
import com.donatrack.frontend.dto.api.logistica.PaginaDeCamiones;
import com.donatrack.frontend.dto.vistas.CamionDto;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.forms.CamionForm;
import com.donatrack.frontend.services.CamionesService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class CamionesServiceImplem implements CamionesService {

  private static final Logger log = LoggerFactory.getLogger(CamionesServiceImplem.class);

  private final RestClient restClientLogistica;

  public CamionesServiceImplem(RestClient restClientLogistica) {
    this.restClientLogistica = restClientLogistica;
  }

  @Override
  public PaginaDeCamiones obtenerCamiones(CamionQuery query) {
    CamionQuery queryFinal = query != null ? query : new CamionQuery();
    try {
      PaginaDeCamiones pagina = restClientLogistica.get()
          .uri(uriBuilder -> uriBuilder
              .path("/api/camiones")
              .queryParams(queryFinal.toQueryParams())
              .build())
          .retrieve()
          .body(PaginaDeCamiones.class);
      return pagina != null ? pagina : new PaginaDeCamiones(List.of(), 0, 0, 0, 0);
    } catch (RestClientException ex) {
      log.warn("No se pudieron obtener los camiones desde servicio-logistica", ex);
      throw new BackendNoDisponibleException(
          "El servicio de logística no está disponible en este momento. "
              + "Probá nuevamente en unos minutos.");
    }
  }

  @Override
  public List<CamionDto> obtenerCamiones() {
    try {
      return obtenerCamiones(new CamionQuery()).content();
    } catch (BackendNoDisponibleException ex) {
      return List.of();
    }
  }

  @Override
  public CamionDto obtenerCamion(String camionId) {
    try {
      return restClientLogistica.get()
          .uri("/api/camiones/{id}", camionId)
          .retrieve()
          .body(CamionDto.class);
    } catch (HttpClientErrorException.NotFound ex) {
      log.warn("Camión {} no encontrado en servicio-logistica", camionId);
      return null;
    } catch (RestClientException ex) {
      log.warn("No se pudo obtener el camión {} desde servicio-logistica", camionId, ex);
      throw new BackendNoDisponibleException(
          "No se pudo conectar con el servicio de logística en este momento.");
    }
  }

  @Override
  public void crearCamion(CamionForm camionForm) {
    restClientLogistica.post()
        .uri("/api/camiones")
        .body(camionForm)
        .retrieve()
        .toBodilessEntity();
  }

  @Override
  public void modificarCamion(String id, CamionForm camionForm) {
    CamionDto dto = new CamionDto(
        id,
        camionForm.getVolumen(),
        camionForm.getAltura(),
        camionForm.getCapacidadCarga(),
        camionForm.getPatente()
    );
    restClientLogistica.patch()
        .uri("/api/camiones/{id}", id)
        .body(dto)
        .retrieve()
        .toBodilessEntity();
  }

  @Override
  public void eliminarCamion(String camionId) {
    restClientLogistica.delete()
        .uri("/api/camiones/{id}", camionId)
        .retrieve()
        .toBodilessEntity();
  }

  @Override
  public void planificarRutas() {
    restClientLogistica.post()
        .uri("/api/entregas/planificaciones")
        .retrieve()
        .toBodilessEntity();
  }
}
