package com.donatrack.scriptcamiones.cliente;

import com.donatrack.scriptcamiones.dto.RutaDiariaDto;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class RutasClient {

  private static final Logger LOG = LoggerFactory.getLogger(RutasClient.class);
  private static final Duration TIMEOUT_REQUEST = Duration.ofSeconds(10);
  private static final int DEFAULT_MAX_INTENTOS = 3;
  private static final long DEFAULT_BACKOFF_INICIAL_MS = 1000L;
  private static final TypeReference<List<RutaDiariaDto>> TIPO_LISTA_RUTAS =
      new ListaRutasTypeReference();

  private static final class ListaRutasTypeReference extends TypeReference<List<RutaDiariaDto>> {
  }

  private final HttpClient httpClient;
  private final ObjectMapper objectMapper;
  private final String baseUrl;
  private final int maxIntentos;
  private final long backoffInicialMs;
  private final Pausa pausa;

  public RutasClient(String baseUrl) {
    this(
        HttpClient.newBuilder().connectTimeout(TIMEOUT_REQUEST).build(),
        new ObjectMapper(),
        baseUrl,
        DEFAULT_MAX_INTENTOS,
        DEFAULT_BACKOFF_INICIAL_MS,
        Thread::sleep
    );
  }

  @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Colaboradores inyectados")
  public RutasClient(
      HttpClient httpClient,
      ObjectMapper objectMapper,
      String baseUrl,
      int maxIntentos,
      long backoffInicialMs,
      Pausa pausa
  ) {
    this.httpClient = Objects.requireNonNull(httpClient, "httpClient");
    this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper").copy();
    this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl");
    if (maxIntentos < 1) {
      throw new IllegalArgumentException("maxIntentos debe ser >= 1");
    }
    this.maxIntentos = maxIntentos;
    this.backoffInicialMs = Math.max(0L, backoffInicialMs);
    this.pausa = Objects.requireNonNull(pausa, "pausa");
  }

  public List<RutaDiariaDto> obtenerRutasDeHoy() throws ClienteRemotoException {
    URI uri = URI.create(baseUrl + "/api/entregas/diarias/hoy");
    HttpRequest request = HttpRequest.newBuilder(uri)
        .timeout(TIMEOUT_REQUEST)
        .header("Accept", "application/json")
        .GET()
        .build();

    ClienteRemotoException ultimoError = null;

    for (int intento = 1; intento <= maxIntentos; intento++) {
      try {
        HttpResponse<String> response = httpClient.send(
            request,
            HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
        );
        int status = response.statusCode();
        if (status >= 200 && status < 300) {
          List<RutaDiariaDto> rutas = objectMapper.readValue(
              response.body(),
              TIPO_LISTA_RUTAS
          );
          return rutas != null ? List.copyOf(rutas) : List.of();
        }
        if (status >= 500) {
          ultimoError = new ClienteRemotoException(
              "servicio-logistica respondio HTTP " + status + " en " + uri);
        } else {
          throw new ClienteRemotoException(
              "Respuesta inesperada de servicio-logistica HTTP " + status + " en " + uri);
        }
      } catch (ClienteRemotoException ex) {
        throw ex;
      } catch (IOException ex) {
        ultimoError = new ClienteRemotoException(
            "No se pudo conectar con servicio-logistica en " + uri + ": " + ex.getMessage(), ex);
      } catch (InterruptedException ex) {
        Thread.currentThread().interrupt();
        throw new ClienteRemotoException("Interrumpido al consultar " + uri, ex);
      }

      if (intento < maxIntentos) {
        long espera = backoffInicialMs * (1L << (intento - 1));
        LOG.warn("Intento {}/{} fallido consultando rutas ({}). Reintentando en {} ms...",
            intento, maxIntentos, ultimoError.getMessage(), espera);
        esperar(espera);
      }
    }

    throw ultimoError != null
        ? ultimoError
        : new ClienteRemotoException("Fallo desconocido consultando " + uri);
  }

  private void esperar(long millis) throws ClienteRemotoException {
    if (millis <= 0L) {
      return;
    }
    try {
      pausa.esperarMillis(millis);
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
      throw new ClienteRemotoException("Espera de reintento interrumpida", ex);
    }
  }
}

