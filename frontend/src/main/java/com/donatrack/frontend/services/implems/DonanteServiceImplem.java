package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.api.donaciones.DonanteQuery;
import com.donatrack.frontend.dto.api.donaciones.PaginaDeDonantes;
import com.donatrack.frontend.dto.vistas.DonanteDto;
import com.donatrack.frontend.dto.vistas.MetricasDonanteDto;
import com.donatrack.frontend.exceptions.SesionExpiradaException;
import com.donatrack.frontend.services.DonanteService;
import com.donatrack.frontend.services.GraphQLDonacionesService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DonanteServiceImplem implements DonanteService {

  private static final Logger log = LoggerFactory.getLogger(DonanteServiceImplem.class);
  private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
  private static final int MAX_INTENTOS_PERFIL = 2;
  private static final long ESPERA_REINTENTO_PERFIL_MS = 150L;

  private final RestClient restClient;
  private final GraphQLDonacionesService graphQLDonacionesService;

  public DonanteServiceImplem(
      RestClient restClient, GraphQLDonacionesService graphQLDonacionesService) {
    this.restClient = restClient;
    this.graphQLDonacionesService = graphQLDonacionesService;
  }

  @Override
  public PaginaDeDonantes obtenerDontantes(DonanteQuery query) {
    DonanteQuery queryFinal = query != null ? query : new DonanteQuery();
    String busqueda = queryFinal.getQ() != null && !queryFinal.getQ().isBlank()
        ? queryFinal.getQ().trim()
        : null;
    String nombre = busqueda == null ? queryFinal.getNombre() : null;
    String apellido = busqueda == null ? queryFinal.getApellido() : null;

    // 1. Intentar vía GraphQL
    try {
      Page<DonanteDto> graphQLPage = graphQLDonacionesService.obtenerDonantes(
          busqueda,
          nombre,
          apellido,
          queryFinal.getTipoDonante() != null ? queryFinal.getTipoDonante().name() : null,
          queryFinal.getPage(),
          queryFinal.getSize());

      if (graphQLPage != null) {
        return new PaginaDeDonantes(
            graphQLPage.getContent(),
            graphQLPage.getTotalPages(),
            graphQLPage.getTotalElements(),
            graphQLPage.getSize(),
            graphQLPage.getNumber() + 1);
      }
    } catch (Exception e) {
      log.warn(
          "Error consultando donantes vía GraphQL, usando REST como fallback: {}",
          e.getMessage());
    }

    // 2. Fallback a REST
    try {
      PaginaDeDonantes pagina = this.restClient.get()
          .uri(builder -> builder.path("/api/donantes")
              .queryParams(queryFinal.toQueryParams())
              .build())
          .retrieve()
          .body(PaginaDeDonantes.class);
      if (pagina != null) {
        return pagina;
      }
    } catch (RestClientException e) {
      log.warn("Error consultando donantes vía REST: {}", e.getMessage());
    }

    return new PaginaDeDonantes(List.of(), 1, 0, queryFinal.getSize(), queryFinal.getPage());
  }

  @Override
  public DonanteDto obtenerDonantePorId(Long id) {
    if (id == null) {
      return null;
    }
    // 1. Intentar vía GraphQL
    try {
      DonanteDto donante = graphQLDonacionesService.obtenerDonantePorId(id);
      if (donante != null) {
        return donante;
      }
    } catch (Exception e) {
      log.warn(
          "Error consultando donante {} vía GraphQL, usando REST como fallback: {}",
          id,
          e.getMessage());
    }

    // 2. Fallback a REST
    try {
      return this.restClient.get()
          .uri("/api/donantes/{id}", id)
          .retrieve()
          .body(DonanteDto.class);
    } catch (RestClientException e) {
      log.warn("Error consultando donante {} vía REST: {}", id, e.getMessage());
      return null;
    }
  }

  @Override
  public Optional<DonanteDto> obtenerMiPerfil() {
    for (int intento = 1; intento <= MAX_INTENTOS_PERFIL; intento++) {
      try {
        return Optional.ofNullable(this.restClient.get()
            .uri("/api/donantes/me")
            .retrieve()
            .body(DonanteDto.class));
      } catch (SesionExpiradaException ex) {
        throw ex;
      } catch (RestClientResponseException ex) {
        int status = ex.getStatusCode().value();
        if (status < 500 || intento >= MAX_INTENTOS_PERFIL) {
          log.debug(
              "No se pudo obtener el perfil del donante autenticado (HTTP {}): {}",
              status,
              ex.getMessage());
          return Optional.empty();
        }
        log.debug(
            "Fallo transitorio HTTP {} al consultar /api/donantes/me; reintentando ({}/{})",
            status,
            intento,
            MAX_INTENTOS_PERFIL);
      } catch (RestClientException ex) {
        if (intento >= MAX_INTENTOS_PERFIL) {
          log.debug("No se pudo obtener el perfil del donante autenticado: {}", ex.getMessage());
          return Optional.empty();
        }
        log.debug(
            "Error transitorio al consultar /api/donantes/me; reintentando ({}/{}): {}",
            intento,
            MAX_INTENTOS_PERFIL,
            ex.getMessage());
      }
      esperarAntesDeReintento(ESPERA_REINTENTO_PERFIL_MS);
    }
    return Optional.empty();
  }

  private void esperarAntesDeReintento(long milisegundos) {
    try {
      Thread.sleep(milisegundos);
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
    }
  }

  @Override
  public MetricasDonanteDto obtenerMetricasDeDonante(Long donanteId) {
    MetricasDonanteDto vacias = new MetricasDonanteDto(0L, 0L, 0, Map.of());
    if (donanteId == null) {
      return vacias;
    }
    try {
      MetricasDonanteDto metricas = this.restClient.get()
          .uri("/api/donantes/{id}/metricas", donanteId)
          .retrieve()
          .body(MetricasDonanteDto.class);
      return metricas != null ? metricas : vacias;
    } catch (RestClientException e) {
      return vacias;
    }
  }

  @Override
  public Optional<MetricasDonanteDto> buscarMetricasDeDonante(Long donanteId) {
    if (donanteId == null) {
      return Optional.empty();
    }
    try {
      return Optional.ofNullable(this.restClient.get()
          .uri("/api/donantes/{id}/metricas", donanteId)
          .retrieve()
          .body(MetricasDonanteDto.class));
    } catch (RestClientException e) {
      return Optional.empty();
    }
  }

  @Override
  public void importarDonantesPorCsv(MultipartFile file) {
    if (file == null || file.isEmpty()) {
      throw new IllegalArgumentException("El archivo CSV no puede estar vacío.");
    }

    String nombreArchivo = file.getOriginalFilename();
    if (nombreArchivo == null || !nombreArchivo.toLowerCase(Locale.ROOT).endsWith(".csv")) {
      throw new IllegalArgumentException(
          "El archivo seleccionado debe tener extensión .csv.");
    }

    byte[] bytes;
    try {
      bytes = file.getBytes();
    } catch (IOException e) {
      throw new IllegalArgumentException("No se pudo leer el archivo CSV seleccionado.", e);
    }

    ByteArrayResource resource = new ByteArrayResource(bytes) {
      @Override
      public String getFilename() {
        return nombreArchivo;
      }
    };

    MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
    body.add("file", resource);

    try {
      this.restClient.post()
          .uri("/api/donantes/csv")
          .contentType(MediaType.MULTIPART_FORM_DATA)
          .body(body)
          .retrieve()
          .toBodilessEntity();
    } catch (RestClientResponseException ex) {
      int status = ex.getStatusCode().value();
      log.warn("Error HTTP {} al importar CSV: {}", status, ex.getResponseBodyAsString());
      if (status >= 400 && status < 500) {
        String detalle = extraerMensajeAmigable(ex.getResponseBodyAsString());
        throw new IllegalArgumentException(detalle, ex);
      }
      throw new IllegalArgumentException(
          "El servicio de donaciones no pudo procesar el CSV en este momento. "
              + "Intentá nuevamente en unos minutos.",
          ex);
    } catch (RestClientException ex) {
      log.warn("Error de comunicación al importar CSV: {}", ex.getMessage());
      throw new IllegalArgumentException(
          "No se pudo conectar con el servicio de donaciones. "
              + "Intentá nuevamente en unos minutos.",
          ex);
    }
  }

  private String extraerMensajeAmigable(String cuerpo) {
    String fallback =
        "El archivo CSV es inválido. Verificá que tenga extensión .csv y el formato esperado.";
    if (cuerpo == null || cuerpo.isBlank()) {
      return fallback;
    }
    String trimmed = cuerpo.trim();
    if (trimmed.startsWith("{")) {
      try {
        JsonNode root = OBJECT_MAPPER.readTree(trimmed);
        if (root.has("message") && root.get("message").isTextual()
            && !root.get("message").asText().isBlank()) {
          return root.get("message").asText();
        }
        Iterator<JsonNode> elements = root.elements();
        while (elements.hasNext()) {
          JsonNode node = elements.next();
          if (node.isTextual() && !node.asText().isBlank()) {
            return node.asText();
          }
        }
      } catch (IOException ignored) {
        return fallback;
      }
      return fallback;
    }
    if (trimmed.startsWith("<") || trimmed.length() > 300) {
      return fallback;
    }
    return trimmed;
  }
}

