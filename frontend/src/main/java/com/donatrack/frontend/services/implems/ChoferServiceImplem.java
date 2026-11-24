package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.config.ExtractorMensajeError;
import com.donatrack.frontend.dto.api.logistica.EntregaFallidaRequestDto;
import com.donatrack.frontend.dto.api.logistica.RutaChoferApiDto;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.services.ChoferService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class ChoferServiceImplem implements ChoferService {

  private static final Logger log = LoggerFactory.getLogger(ChoferServiceImplem.class);

  private final RestClient restClient;

  public ChoferServiceImplem(RestClient restClient) {
    this.restClient = restClient;
  }

  @Override
  public List<RutaChoferApiDto> obtenerRutasDelDia() {
    try {
      List<RutaChoferApiDto> rutas = this.restClient.get()
          .uri("/api/entregas/diarias/panel")
          .retrieve()
          .body(new ParameterizedTypeReference<List<RutaChoferApiDto>>() {});
      return rutas != null ? List.copyOf(rutas) : List.of();
    } catch (HttpClientErrorException.Forbidden | HttpClientErrorException.Unauthorized e) {
      log.warn("Acceso denegado al consultar rutas del chofer: {}", e.getMessage());
      throw new IllegalStateException("No tenés permisos para consultar las rutas asignadas.", e);
    } catch (RestClientException e) {
      log.warn("No se pudieron consultar las rutas en servicio-logistica: {}", e.getMessage());
      throw new BackendNoDisponibleException(
          "El servicio de logística no está disponible en este momento. Probá en unos minutos.");
    }
  }

  @Override
  public void iniciarTraslado(String entregaDiariaId) {
    try {
      this.restClient.post()
          .uri("/api/entregas/diarias/{id}/traslado", entregaDiariaId)
          .retrieve()
          .toBodilessEntity();
    } catch (HttpClientErrorException.BadRequest e) {
      String detalle = ExtractorMensajeError.extraer(
          e, "No se pudo iniciar el recorrido para esa ruta.");
      throw new IllegalArgumentException(detalle, e);
    } catch (HttpClientErrorException.NotFound e) {
      throw new IllegalArgumentException("No se encontró la ruta indicada.", e);
    } catch (HttpClientErrorException.Forbidden | HttpClientErrorException.Unauthorized e) {
      throw new IllegalStateException("No tenés permisos para iniciar este recorrido.", e);
    } catch (RestClientException e) {
      log.warn("Error al iniciar traslado de ruta {}: {}", entregaDiariaId, e.getMessage());
      throw new BackendNoDisponibleException(
          "No se pudo conectar con el servicio de logística para iniciar el recorrido.");
    }
  }

  @Override
  public void registrarFalla(Long entregaId, String motivo) {
    try {
      this.restClient.post()
          .uri("/api/entregas/{id}/falla", entregaId)
          .contentType(MediaType.APPLICATION_JSON)
          .body(new EntregaFallidaRequestDto(motivo))
          .retrieve()
          .toBodilessEntity();
    } catch (HttpClientErrorException.BadRequest e) {
      String detalle = ExtractorMensajeError.extraer(
          e, "No se pudo registrar la falla de la entrega.");
      throw new IllegalArgumentException(detalle, e);
    } catch (HttpClientErrorException.NotFound e) {
      throw new IllegalArgumentException("No se encontró la entrega indicada.", e);
    } catch (HttpClientErrorException.Forbidden | HttpClientErrorException.Unauthorized e) {
      throw new IllegalStateException("No tenés permisos para reportar fallas de entrega.", e);
    } catch (RestClientException e) {
      log.warn("Error al registrar falla en entrega {}: {}", entregaId, e.getMessage());
      throw new BackendNoDisponibleException(
          "No se pudo conectar con el servicio de logística para registrar la incidencia.");
    }
  }

  @Override
  public void regresarDeposito(Long entregaId) {
    try {
      this.restClient.post()
          .uri("/api/entregas/{id}/deposito", entregaId)
          .retrieve()
          .toBodilessEntity();
    } catch (HttpClientErrorException.BadRequest e) {
      String detalle = ExtractorMensajeError.extraer(
          e, "No se pudo confirmar el regreso al depósito de la entrega.");
      throw new IllegalArgumentException(detalle, e);
    } catch (HttpClientErrorException.NotFound e) {
      throw new IllegalArgumentException("No se encontró la entrega indicada.", e);
    } catch (HttpClientErrorException.Forbidden | HttpClientErrorException.Unauthorized e) {
      throw new IllegalStateException(
          "No tenés permisos para confirmar el regreso al depósito.", e);
    } catch (RestClientException e) {
      log.warn(
          "Error al confirmar regreso a depósito de entrega {}: {}",
          entregaId,
          e.getMessage());
      throw new BackendNoDisponibleException(
          "No se pudo conectar con el servicio de logística para confirmar el regreso.");
    }
  }
}
