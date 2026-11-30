package com.donatrack.frontend.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

class ExtractorMensajeErrorTest {

  private static final String DEFECTO = "Error por defecto";

  @Test
  @DisplayName("Extrae campo message o detail desde cuerpo JSON")
  void extraeCamposPrioritariosJson() {
    String jsonMessage = "{\"status\":400,\"message\":\"La patente ya existe.\"}";
    assertThat(ExtractorMensajeError.extraerDeCuerpo(jsonMessage, DEFECTO))
        .isEqualTo("La patente ya existe.");

    String jsonDetail = "{\"detail\":\"No hay stock disponible.\"}";
    assertThat(ExtractorMensajeError.extraerDeCuerpo(jsonDetail, DEFECTO))
        .isEqualTo("No hay stock disponible.");
  }

  @Test
  @DisplayName("Extrae primer error legible desde nodo errors array o mapa")
  void extraeDesdeErrorsArrayYMapa() {
    String jsonArray = "{\"errors\":[{\"message\":\"Cantidad inválida.\"}]}";
    assertThat(ExtractorMensajeError.extraerDeCuerpo(jsonArray, DEFECTO))
        .isEqualTo("Cantidad inválida.");

    String jsonMapa = "{\"errors\":{\"motivo\":\"El motivo es obligatorio.\"}}";
    assertThat(ExtractorMensajeError.extraerDeCuerpo(jsonMapa, DEFECTO))
        .isEqualTo("El motivo es obligatorio.");
  }

  @Test
  @DisplayName("Rechaza HTML, stacktraces, URLs y textos excesivamente largos")
  void rechazaHtmlStacktraceUrlsYLargos() {
    assertThat(ExtractorMensajeError.extraerDeCuerpo("<html><body>502</body></html>", DEFECTO))
        .isEqualTo(DEFECTO);
    assertThat(ExtractorMensajeError.extraerDeCuerpo(
        "java.lang.IllegalStateException en servicio", DEFECTO)).isEqualTo(DEFECTO);
    assertThat(ExtractorMensajeError.extraerDeCuerpo(
        "Fallo en http://servicio-logistica:8083/camiones", DEFECTO)).isEqualTo(DEFECTO);
    assertThat(ExtractorMensajeError.extraerDeCuerpo("a".repeat(300), DEFECTO))
        .isEqualTo(DEFECTO);
  }

  @Test
  @DisplayName("Extrae mensaje limpio desde RestClientResponseException")
  void extraeDesdeRestClientResponseException() {
    HttpClientErrorException ex = HttpClientErrorException.create(
        HttpStatus.BAD_REQUEST,
        "Bad Request",
        HttpHeaders.EMPTY,
        "{\"motivo\":\"Fecha límite pasada\"}".getBytes(StandardCharsets.UTF_8),
        StandardCharsets.UTF_8);

    assertThat(ExtractorMensajeError.extraer(ex, DEFECTO))
        .isEqualTo("Fecha límite pasada");
    assertThat(ExtractorMensajeError.extraer(null, DEFECTO)).isEqualTo(DEFECTO);
  }

  @Test
  @DisplayName("H-03: filtra textos genéricos HTTP en inglés pero conserva mensajes de fallback en español")
  void filtraErroresGenericosHttpYConservaFallbackEspanol() {
    HttpServerErrorException ex500 = HttpServerErrorException.create(
        HttpStatus.INTERNAL_SERVER_ERROR,
        "Internal Server Error",
        HttpHeaders.EMPTY,
        "{\"status\":500,\"error\":\"Internal Server Error\",\"path\":\"/api/x\"}"
            .getBytes(StandardCharsets.UTF_8),
        StandardCharsets.UTF_8);

    assertThat(ExtractorMensajeError.extraer(ex500, DEFECTO)).isEqualTo(DEFECTO);

    HttpServerErrorException ex503 = HttpServerErrorException.create(
        HttpStatus.SERVICE_UNAVAILABLE,
        "Service Unavailable",
        HttpHeaders.EMPTY,
        "{\"status\":503,\"message\":\"El servicio no está disponible temporalmente.\"}"
            .getBytes(StandardCharsets.UTF_8),
        StandardCharsets.UTF_8);

    assertThat(ExtractorMensajeError.extraer(ex503, DEFECTO))
        .isEqualTo("El servicio no está disponible temporalmente.");
  }
}
