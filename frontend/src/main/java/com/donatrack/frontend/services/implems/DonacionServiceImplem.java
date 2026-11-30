package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.api.RestPage;
import com.donatrack.frontend.dto.api.donaciones.AsignacionRankingRequestDto;
import com.donatrack.frontend.dto.api.donaciones.ComandoTransicion;
import com.donatrack.frontend.dto.api.donaciones.ComandoTransicionDto;
import com.donatrack.frontend.dto.api.donaciones.DonacionSegmentadaDto;
import com.donatrack.frontend.dto.api.donaciones.DonacionSegmentadaQuery;
import com.donatrack.frontend.dto.api.donaciones.TipoEstadoDonacion;
import com.donatrack.frontend.dto.vistas.BienDto;
import com.donatrack.frontend.dto.vistas.DonacionDto;
import com.donatrack.frontend.dto.vistas.RankingNecesidadesDto;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.forms.AsignacionForm;
import com.donatrack.frontend.forms.DonacionForm;
import com.donatrack.frontend.services.DonacionService;
import com.donatrack.frontend.services.GraphQLDonacionesService;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class DonacionServiceImplem implements DonacionService {

  private static final Logger log = LoggerFactory.getLogger(DonacionServiceImplem.class);
  private static final int PAGE_SIZE = 6;
  private static final ParameterizedTypeReference<RestPage<DonacionSegmentadaDto>> TIPO_PAGINA =
      new ParameterizedTypeReference<>() {};
  private static final ParameterizedTypeReference<List<RankingNecesidadesDto>> TIPO_RANKINGS =
      new ParameterizedTypeReference<>() {};

  private final RestClient restClient;
  private final RestClient uploadRestClient;
  private final GraphQLDonacionesService graphQLDonacionesService;

  public DonacionServiceImplem(RestClient restClient) {
    this(restClient, null, restClient);
  }

  public DonacionServiceImplem(
      RestClient restClient,
      GraphQLDonacionesService graphQLDonacionesService) {
    this(restClient, graphQLDonacionesService, restClient);
  }

  @Autowired
  public DonacionServiceImplem(
      RestClient restClient,
      GraphQLDonacionesService graphQLDonacionesService,
      @Qualifier("uploadRestClient") RestClient uploadRestClient) {
    this.restClient = restClient;
    this.graphQLDonacionesService = graphQLDonacionesService;
    this.uploadRestClient = uploadRestClient != null ? uploadRestClient : restClient;
  }

  @Override
  public int crearDonacion(DonacionForm donacionForm) {
    if (donacionForm == null) {
      throw new IllegalArgumentException("El formulario de donación no puede ser nulo");
    }

    List<BienDto> bienes = donacionForm.getBienes() == null
        ? List.of()
        : donacionForm.getBienes().stream()
            .filter(Objects::nonNull)
            .map(b -> new BienDto(
                b.getDescripcion(),
                b.getFoto() != null && !b.getFoto().isBlank() ? b.getFoto() : null,
                b.getMagnitud(),
                b.getCantidad(),
                b.getSubcategoria() != null ? b.getSubcategoria().trim() : null,
                b.isPerecedero(),
                b.isEsNuevo(),
                b.getFechaVencimiento()))
            .toList();

    DonacionDto donacionDto = new DonacionDto(
        donacionForm.getDonanteId(),
        donacionForm.getDescripcion(),
        bienes);

    JsonNode response = this.uploadRestClient.post()
        .uri("/api/donaciones")
        .contentType(MediaType.APPLICATION_JSON)
        .body(donacionDto)
        .retrieve()
        .body(JsonNode.class);

    if (response != null
        && response.has("donacionesSegmentadas")
        && response.get("donacionesSegmentadas").isArray()
        && !response.get("donacionesSegmentadas").isEmpty()) {
      return response.get("donacionesSegmentadas").size();
    }
    return 1;
  }

  @Override
  public Page<DonacionSegmentadaDto> obtenerDonacionesEnDeposito(Long numPag) {
    long pagina = (numPag == null || numPag < 1) ? 1L : numPag;

    if (graphQLDonacionesService != null) {
      try {
        Page<DonacionSegmentadaDto> graphQLPage =
            graphQLDonacionesService.obtenerDonacionesSegmentadas(
                "EN_DEPOSITO",
                null,
                null,
                null,
                null,
                null,
                (int) pagina,
                PAGE_SIZE);
        if (graphQLPage != null) {
          return graphQLPage;
        }
      } catch (Exception e) {
        log.warn(
            "Error consultando donaciones en depósito vía GraphQL, usando REST como fallback: {}",
            e.getMessage());
      }
    }

    DonacionSegmentadaQuery query = DonacionSegmentadaQuery.builder()
        .page((int) pagina)
        .size(PAGE_SIZE)
        .estado(TipoEstadoDonacion.EN_DEPOSITO)
        .build();

    try {
      Page<DonacionSegmentadaDto> response = this.restClient.get()
          .uri(uriBuilder -> uriBuilder
              .path("/api/donaciones/segmentadas")
              .queryParams(query.toQueryParams())
              .build())
          .retrieve()
          .body(TIPO_PAGINA);

      return response != null ? response : Page.empty();
    } catch (RestClientException e) {
      log.warn("Error consultando donaciones en depósito vía REST: {}", e.getMessage());
      return Page.empty();
    }
  }

  @Override
  public List<DonacionSegmentadaDto> obtenerDonacionesEntregaFallida() {
    DonacionSegmentadaQuery query = DonacionSegmentadaQuery.builder()
        .page(1)
        .size(50)
        .estado(TipoEstadoDonacion.ENTREGA_FALLIDA)
        .build();

    try {
      Page<DonacionSegmentadaDto> response = this.restClient.get()
          .uri(uriBuilder -> uriBuilder
              .path("/api/donaciones/segmentadas")
              .queryParams(query.toQueryParams())
              .build())
          .retrieve()
          .body(TIPO_PAGINA);

      return response != null ? response.getContent() : List.of();
    } catch (RestClientException e) {
      log.warn("Error consultando entregas fallidas vía REST: {}", e.getMessage());
      return List.of();
    }
  }

  @Override
  public Optional<DonacionSegmentadaDto> obtenerDonacionSegmentadaPorId(Long donacionSegmentadaId) {
    if (donacionSegmentadaId == null) {
      return Optional.empty();
    }
    try {
      DonacionSegmentadaDto dto = this.restClient.get()
          .uri("/api/donaciones/segmentadas/{id}", donacionSegmentadaId)
          .retrieve()
          .body(DonacionSegmentadaDto.class);
      return Optional.ofNullable(dto);
    } catch (HttpClientErrorException.NotFound e) {
      return Optional.empty();
    } catch (RestClientException e) {
      log.warn(
          "Error consultando donación segmentada {} vía REST: {}",
          donacionSegmentadaId,
          e.getMessage());
      return Optional.empty();
    }
  }

  @Override
  public List<RankingNecesidadesDto> obtenerRankingAlgoritmos(Long donacionSegmentadaId) {
    if (donacionSegmentadaId == null) {
      return List.of();
    }

    if (graphQLDonacionesService != null) {
      try {
        List<RankingNecesidadesDto> response =
            graphQLDonacionesService.obtenerRankingsPorDonacion(donacionSegmentadaId);
        if (response != null && !response.isEmpty()) {
          return response;
        }
      } catch (Exception e) {
        log.warn(
            "Error consultando rankings de donación {} vía GraphQL, usando REST como fallback: {}",
            donacionSegmentadaId,
            e.getMessage());
      }
    }

    try {
      List<RankingNecesidadesDto> response = this.restClient.get()
          .uri("/api/rankings/{id}", donacionSegmentadaId)
          .retrieve()
          .body(TIPO_RANKINGS);

      return response != null ? response : List.of();
    } catch (RestClientException e) {
      log.warn(
          "Error consultando rankings de donación {} vía REST: {}",
          donacionSegmentadaId,
          e.getMessage());
      return List.of();
    }
  }

  @Override
  public void asignarDonacion(AsignacionForm asignacionForm) {
    if (asignacionForm == null) {
      throw new IllegalArgumentException("El formulario de asignación no puede ser nulo");
    }

    AsignacionRankingRequestDto requestDto = new AsignacionRankingRequestDto(
        asignacionForm.getDonacionId(),
        asignacionForm.getNecesidadMaterialId());

    this.restClient.post()
        .uri("/api/rankings/asignacion")
        .contentType(MediaType.APPLICATION_JSON)
        .body(requestDto)
        .retrieve()
        .toBodilessEntity();
  }

  @Override
  public void ejecutarAsignacion() {
    this.restClient.post()
        .uri("/api/rankings/ejecucion")
        .retrieve()
        .toBodilessEntity();
  }

  @Override
  public void cambiarEstado(Long donacionId, ComandoTransicion tipoEstadoDonacion) {
    if (donacionId == null || tipoEstadoDonacion == null) {
      throw new IllegalArgumentException(
          "El ID de la donación y el comando de transición no pueden ser nulos");
    }

    ComandoTransicionDto comandoTransicionDto = new ComandoTransicionDto(
        tipoEstadoDonacion,
        null,
        null,
        null);

    try {
      this.restClient.post()
          .uri("/api/donaciones/segmentadas/{id}/transiciones", donacionId)
          .contentType(MediaType.APPLICATION_JSON)
          .body(comandoTransicionDto)
          .retrieve()
          .toBodilessEntity();
    } catch (RestClientException e) {
      log.warn("Error cambiando estado de donación {}: {}", donacionId, e.getMessage());
      throw new BackendNoDisponibleException(
          "No pudimos actualizar el estado de la donación en este momento.");
    }
  }
}
