package com.donatrack.scriptcamiones.cliente;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.donatrack.scriptcamiones.dto.RutaDiariaDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RutasClientTest {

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
  void reintentaAnteError5xxYParseaRutasCorrectamente() throws Exception {
    AtomicInteger llamadas = new AtomicInteger(0);
    String jsonOk = """
        [
          {
            "camionId": "6520a0000000000000000001",
            "patente": "AB 123 CD",
            "deposito": { "latitud": -34.3556, "longitud": -58.42015 },
            "paradas": [
              { "numero": 1, "direccion": "Escobar", "latitud": -34.35115, "longitud": -58.7898 }
            ]
          }
        ]
        """;

    server.createContext("/api/entregas/diarias/hoy", exchange -> {
      int n = llamadas.incrementAndGet();
      if (n == 1) {
        responder(exchange, 503, "temporalmente no disponible");
      } else {
        responder(exchange, 200, jsonOk);
      }
    });
    server.start();

    RutasClient client = new RutasClient(
        HttpClient.newHttpClient(),
        new ObjectMapper(),
        baseUrl,
        3,
        10L,
        ms -> {}
    );

    List<RutaDiariaDto> rutas = client.obtenerRutasDeHoy();

    assertThat(llamadas.get()).isEqualTo(2);
    assertThat(rutas).hasSize(1);
    assertThat(rutas.get(0).camionId()).isEqualTo("6520a0000000000000000001");
    assertThat(rutas.get(0).paradas()).hasSize(1);
  }

  @Test
  void lanzaExcepcionCuandoFallaCon4xxSinReintentar() {
    AtomicInteger llamadas = new AtomicInteger(0);
    server.createContext("/api/entregas/diarias/hoy", exchange -> {
      llamadas.incrementAndGet();
      responder(exchange, 404, "no encontrado");
    });
    server.start();

    RutasClient client = new RutasClient(
        HttpClient.newHttpClient(),
        new ObjectMapper(),
        baseUrl,
        3,
        10L,
        ms -> {}
    );

    assertThatThrownBy(client::obtenerRutasDeHoy)
        .isInstanceOf(ClienteRemotoException.class);
    assertThat(llamadas.get()).isEqualTo(1);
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

