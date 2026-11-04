package com.donatrack.scriptcamiones.cliente;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import com.donatrack.scriptcamiones.dto.ParadaRutaDto;
import com.donatrack.scriptcamiones.dto.PuntoDto;
import com.donatrack.scriptcamiones.dto.RutaDiariaDto;
import com.donatrack.scriptcamiones.modelo.Trayecto;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OsrmClientTest {

  private HttpServer server;
  private String baseUrl;

  @BeforeEach
  void iniciarServidor() throws IOException {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
  }

  @AfterEach
  void detenerServidor() {
    if (server != null) {
      server.stop(0);
    }
  }

  @Test
  void construyeUrlConOrdenLonLatReintenta429YExtraeGeometriaDeCalles() throws Exception {
    AtomicInteger llamadas = new AtomicInteger(0);
    AtomicReference<String> uriRecibida = new AtomicReference<>();

    String osrmResponse = """
        {
          "code": "Ok",
          "routes": [
            {
              "legs": [
                {
                  "steps": [
                    {
                      "geometry": {
                        "type": "LineString",
                        "coordinates": [
                          [-58.381600, -34.603700],
                          [-58.381600, -34.593700],
                          [-58.371600, -34.593700]
                        ]
                      }
                    }
                  ]
                },
                {
                  "steps": [
                    {
                      "geometry": {
                        "type": "LineString",
                        "coordinates": [
                          [-58.371600, -34.593700],
                          [-58.381600, -34.593700],
                          [-58.381600, -34.603700]
                        ]
                      }
                    }
                  ]
                }
              ]
            }
          ]
        }
        """;

    server.createContext("/route/v1/driving/", exchange -> {
      uriRecibida.set(exchange.getRequestURI().toString());
      if (llamadas.incrementAndGet() == 1) {
        responder(exchange, 429, "{\"message\":\"Too Many Requests\"}");
      } else {
        responder(exchange, 200, osrmResponse);
      }
    });
    server.start();

    OsrmClient client = new OsrmClient(
        HttpClient.newHttpClient(),
        new ObjectMapper(),
        baseUrl,
        3,
        5L,
        ms -> {}
    );

    RutaDiariaDto ruta = new RutaDiariaDto(
        "6520a0000000000000000001",
        "AB 123 CD",
        new PuntoDto(-34.6037, -58.3816),
        List.of(new ParadaRutaDto(1, "Destino", -34.5937, -58.3716))
    );

    Trayecto trayecto = client.obtenerTrayectoPorCalles(ruta);

    assertThat(llamadas.get()).isEqualTo(2);
    assertThat(uriRecibida.get()).isEqualTo(
        "/route/v1/driving/-58.381600,-34.603700;-58.371600,-34.593700;-58.381600,-34.603700"
            + "?overview=false&geometries=geojson&steps=true"
    );
    assertThat(trayecto.vertices()).hasSize(5);
    assertThat(trayecto.distanciasParadas()).hasSize(1);
    assertThat(trayecto.distanciasParadas().get(0))
        .isCloseTo(trayecto.distanciaTotalMetros() / 2.0, within(0.1));
  }

  @Test
  void rechazaRespuestaNoRouteSinDegradarALineaRecta() {
    server.createContext("/route/v1/driving/", exchange ->
        responder(exchange, 200, "{\"code\":\"NoRoute\",\"routes\":[]}")
    );
    server.start();

    OsrmClient client = new OsrmClient(
        HttpClient.newHttpClient(),
        new ObjectMapper(),
        baseUrl,
        3,
        5L,
        ms -> {}
    );

    RutaDiariaDto ruta = new RutaDiariaDto(
        "6520a0000000000000000001",
        "AB 123 CD",
        new PuntoDto(-34.6037, -58.3816),
        List.of(new ParadaRutaDto(1, "Destino", -34.5937, -58.3716))
    );

    assertThatThrownBy(() -> client.obtenerTrayectoPorCalles(ruta))
        .isInstanceOf(ClienteRemotoException.class)
        .hasMessageContaining("NoRoute");
  }

  private static void responder(
      com.sun.net.httpserver.HttpExchange exchange,
      int status,
      String body
  ) throws IOException {
    byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
    exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
    exchange.sendResponseHeaders(status, bytes.length);
    try (OutputStream os = exchange.getResponseBody()) {
      os.write(bytes);
    }
  }
}

