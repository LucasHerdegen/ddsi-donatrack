package com.donatrack.scriptcamiones.cliente;

import com.donatrack.scriptcamiones.dto.ParadaRutaDto;
import com.donatrack.scriptcamiones.dto.PuntoDto;
import com.donatrack.scriptcamiones.dto.RutaDiariaDto;
import com.donatrack.scriptcamiones.modelo.CoordenadaGeo;
import com.donatrack.scriptcamiones.modelo.Trayecto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.StringJoiner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class OsrmClient {

  private static final Logger LOG = LoggerFactory.getLogger(OsrmClient.class);
  private static final Duration TIMEOUT_REQUEST = Duration.ofSeconds(15);
  private static final int DEFAULT_MAX_INTENTOS = 3;
  private static final long DEFAULT_BACKOFF_INICIAL_MS = 1200L;

  private final HttpClient httpClient;
  private final ObjectMapper objectMapper;
  private final String osrmBaseUrl;
  private final int maxIntentos;
  private final long backoffInicialMs;
  private final Pausa pausa;

  public OsrmClient(String osrmBaseUrl) {
    this(
        HttpClient.newBuilder().connectTimeout(TIMEOUT_REQUEST).build(),
        new ObjectMapper(),
        osrmBaseUrl,
        DEFAULT_MAX_INTENTOS,
        DEFAULT_BACKOFF_INICIAL_MS,
        Thread::sleep
    );
  }

  @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Colaboradores inyectados")
  public OsrmClient(
      HttpClient httpClient,
      ObjectMapper objectMapper,
      String osrmBaseUrl,
      int maxIntentos,
      long backoffInicialMs,
      Pausa pausa
  ) {
    this.httpClient = Objects.requireNonNull(httpClient, "httpClient");
    this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper").copy();
    this.osrmBaseUrl = Objects.requireNonNull(osrmBaseUrl, "osrmBaseUrl");
    if (maxIntentos < 1) {
      throw new IllegalArgumentException("maxIntentos debe ser >= 1");
    }
    this.maxIntentos = maxIntentos;
    this.backoffInicialMs = Math.max(0L, backoffInicialMs);
    this.pausa = Objects.requireNonNull(pausa, "pausa");
  }

  public Trayecto obtenerTrayectoPorCalles(RutaDiariaDto ruta) throws ClienteRemotoException {
    Objects.requireNonNull(ruta, "ruta");
    PuntoDto deposito = Objects.requireNonNull(ruta.deposito(), "ruta.deposito");
    List<ParadaRutaDto> paradasOrdenadas = ruta.paradas().stream()
        .sorted(Comparator.comparingInt(ParadaRutaDto::numero))
        .toList();

    if (paradasOrdenadas.isEmpty()) {
      throw new IllegalArgumentException("La ruta del camion " + ruta.camionId() + " no tiene paradas");
    }

    String coordenadasPath = armarCoordenadasOsrm(deposito, paradasOrdenadas);
    URI uri = URI.create(
        osrmBaseUrl + "/route/v1/driving/" + coordenadasPath
            + "?overview=false&geometries=geojson&steps=true"
    );

    HttpRequest request = HttpRequest.newBuilder(uri)
        .timeout(TIMEOUT_REQUEST)
        .header("Accept", "application/json")
        .header("User-Agent", "DonaTrack-ScriptCamiones/1.0")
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
          return parsearTrayecto(response.body(), paradasOrdenadas.size());
        }
        if (status == 429 || status >= 500) {
          ultimoError = new ClienteRemotoException("OSRM respondio HTTP " + status);
        } else {
          throw new ClienteRemotoException(
              "OSRM rechazo la solicitud con HTTP " + status + ": " + response.body());
        }
      } catch (ClienteRemotoException ex) {
        throw ex;
      } catch (IOException ex) {
        ultimoError = new ClienteRemotoException(
            "Error de red consultando OSRM: " + ex.getMessage(), ex);
      } catch (InterruptedException ex) {
        Thread.currentThread().interrupt();
        throw new ClienteRemotoException("Interrumpido consultando OSRM", ex);
      }

      if (intento < maxIntentos) {
        long espera = backoffInicialMs * (1L << (intento - 1));
        LOG.warn("Intento {}/{} fallido en OSRM para camion {} ({}). Reintentando en {} ms...",
            intento, maxIntentos, ruta.patente(), ultimoError.getMessage(), espera);
        esperar(espera);
      }
    }

    throw ultimoError != null
        ? ultimoError
        : new ClienteRemotoException("No se pudo obtener ruta vial de OSRM");
  }

  private String armarCoordenadasOsrm(PuntoDto deposito, List<ParadaRutaDto> paradas) {
    StringJoiner joiner = new StringJoiner(";");
    joiner.add(formatearPunto(deposito.longitud(), deposito.latitud()));
    for (ParadaRutaDto parada : paradas) {
      joiner.add(formatearPunto(parada.longitud(), parada.latitud()));
    }
    joiner.add(formatearPunto(deposito.longitud(), deposito.latitud()));
    return joiner.toString();
  }

  private String formatearPunto(double longitud, double latitud) {
    return String.format(Locale.ROOT, "%.6f,%.6f", longitud, latitud);
  }

  private Trayecto parsearTrayecto(String json, int cantidadParadas) throws ClienteRemotoException {
    JsonNode root;
    try {
      root = objectMapper.readTree(json);
    } catch (IOException ex) {
      throw new ClienteRemotoException("JSON invalido devuelto por OSRM", ex);
    }

    String code = root.path("code").asText("");
    if (!"Ok".equalsIgnoreCase(code)) {
      throw new ClienteRemotoException("OSRM no encontro ruta vial (code=" + code + ")");
    }

    JsonNode routes = root.path("routes");
    if (!routes.isArray() || routes.isEmpty()) {
      throw new ClienteRemotoException("OSRM devolvio routes vacio");
    }

    JsonNode legs = routes.get(0).path("legs");
    int tramosEsperados = cantidadParadas + 1;
    if (!legs.isArray() || legs.size() != tramosEsperados) {
      throw new ClienteRemotoException(
          "OSRM devolvio " + legs.size() + " tramos, se esperaban " + tramosEsperados);
    }

    List<CoordenadaGeo> vertices = new ArrayList<>();
    List<Double> distanciasParadas = new ArrayList<>(cantidadParadas);
    double distanciaAcumulada = 0.0;

    for (int i = 0; i < legs.size(); i++) {
      JsonNode steps = legs.get(i).path("steps");
      if (!steps.isArray() || steps.isEmpty()) {
        throw new ClienteRemotoException("El tramo " + i + " de OSRM no contiene steps");
      }

      int puntosEnTramo = 0;
      for (JsonNode step : steps) {
        JsonNode coords = step.path("geometry").path("coordinates");
        if (!coords.isArray()) {
          continue;
        }
        for (JsonNode par : coords) {
          if (!par.isArray() || par.size() < 2 || !par.get(0).isNumber() || !par.get(1).isNumber()) {
            throw new ClienteRemotoException("Coordenada GeoJSON invalida en respuesta de OSRM");
          }
          double lon = par.get(0).asDouble();
          double lat = par.get(1).asDouble();
          CoordenadaGeo nuevo = new CoordenadaGeo(lat, lon);
          puntosEnTramo++;

          if (vertices.isEmpty()) {
            vertices.add(nuevo);
          } else {
            CoordenadaGeo anterior = vertices.get(vertices.size() - 1);
            if (Double.compare(anterior.latitud(), nuevo.latitud()) != 0
                || Double.compare(anterior.longitud(), nuevo.longitud()) != 0) {
              distanciaAcumulada += anterior.distanciaMetrosA(nuevo);
              vertices.add(nuevo);
            }
          }
        }
      }

      if (puntosEnTramo == 0) {
        throw new ClienteRemotoException("El tramo " + i + " de OSRM no tiene coordenadas");
      }

      if (i < legs.size() - 1) {
        distanciasParadas.add(distanciaAcumulada);
      }
    }

    if (vertices.size() == 1) {
      vertices.add(vertices.get(0));
    }

    return new Trayecto(vertices, distanciasParadas);
  }

  private void esperar(long millis) throws ClienteRemotoException {
    if (millis <= 0L) {
      return;
    }
    try {
      pausa.esperarMillis(millis);
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
      throw new ClienteRemotoException("Espera de reintento OSRM interrumpida", ex);
    }
  }
}

