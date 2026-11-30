package com.donatrack.servicionotificaciones.service.senders.Email;

import com.donatrack.servicionotificaciones.exceptions.EnvioPermanenteException;
import com.donatrack.servicionotificaciones.exceptions.EnvioTransitorioException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

/**
 * Envío de emails mediante la API nativa de Twilio Email ({@code comms.twilio.com/v1/Emails}),
 * reutilizando las credenciales de Twilio (Account SID + Auth Token) ya usadas para SMS/WhatsApp.
 */
@Slf4j
@Component
@Qualifier("EmailTwilioSender")
public final class EmailTwilioSender implements EmailSender {

  static final String ENDPOINT_POR_DEFECTO = "https://comms.twilio.com/v1/Emails";
  private static final String DOMINIO_TWILIO_EMAIL = "@twilio.email";
  private static final String ASUNTO = "Nueva Notificación de DonaTrack";
  private static final Duration TIMEOUT = Duration.ofSeconds(10);
  private static final ObjectMapper MAPPER = new ObjectMapper();

  private final HttpClient httpClient;
  private final URI endpoint;
  private final String authorization;
  private final String remitente;
  private final String nombreRemitente;
  private final boolean modoSimulado;

  @Autowired
  public EmailTwilioSender(
      @Value("${twilio.account-sid}") String accountSid,
      @Value("${twilio.auth-token}") String authToken,
      @Value("${twilio.email.from:}") String remitente,
      @Value("${twilio.email.from-name:DonaTrack}") String nombreRemitente,
      @Value("${twilio.email.endpoint:" + ENDPOINT_POR_DEFECTO + "}") String endpoint) {
    this.httpClient = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    this.endpoint = URI.create(endpoint);
    this.modoSimulado = esCredencialSimulada(accountSid) || esCredencialSimulada(authToken);
    this.authorization = this.modoSimulado
        ? ""
        : "Basic " + Base64.getEncoder().encodeToString(
            (accountSid.trim() + ":" + authToken.trim()).getBytes(StandardCharsets.UTF_8));
    this.remitente = resolverRemitente(remitente, accountSid);
    this.nombreRemitente = nombreRemitente == null || nombreRemitente.isBlank()
        ? "DonaTrack"
        : nombreRemitente.trim();
    if (this.modoSimulado) {
      log.warn("Twilio Email iniciado en modo simulado (credenciales dummy/vacías); "
          + "los emails se registran sin llamada HTTP externa.");
    } else {
      log.info("Twilio Email activo con remitente {}", this.remitente);
    }
  }

  static String resolverRemitente(String remitente, String accountSid) {
    if (remitente != null && !remitente.isBlank()) {
      return remitente.trim();
    }
    String sid = accountSid == null ? "" : accountSid.trim();
    return sid + DOMINIO_TWILIO_EMAIL;
  }

  private static boolean esCredencialSimulada(String valor) {
    if (valor == null || valor.isBlank()) {
      return true;
    }
    String lower = valor.trim().toLowerCase(Locale.ROOT);
    return lower.startsWith("dummy") || lower.startsWith("reemplazar")
        || lower.startsWith("changeme");
  }

  String construirCuerpo(String email, String mensaje) {
    String texto = mensaje == null ? "" : mensaje;
    String html = "<p>" + HtmlUtils.htmlEscape(texto).replace("\r\n", "\n").replace("\n", "<br/>")
        + "</p>";
    Map<String, Object> cuerpo = Map.of(
        "from", Map.of("address", this.remitente, "name", this.nombreRemitente),
        "to", List.of(Map.of("address", email.trim())),
        "content", Map.of("subject", ASUNTO, "html", html, "text", texto));
    try {
      return MAPPER.writeValueAsString(cuerpo);
    } catch (JsonProcessingException ex) {
      throw new EnvioPermanenteException("No se pudo serializar el email para Twilio", ex);
    }
  }

  @Override
  public void enviar(String email, String mensaje, Long notificacionId) {
    if (this.modoSimulado) {
      log.debug("Twilio Email simulado: notificación {} registrada para {}",
          notificacionId, email);
      return;
    }

    if (!EmailSendGridSender.esEmailAsciiValido(email)) {
      throw new EnvioPermanenteException(
          "Dirección de correo inválida o no ASCII para Twilio Email: " + email);
    }

    HttpRequest request = HttpRequest.newBuilder(this.endpoint)
        .timeout(TIMEOUT)
        .header("Authorization", this.authorization)
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString(
            construirCuerpo(email, mensaje), StandardCharsets.UTF_8))
        .build();

    HttpResponse<String> response;
    try {
      response = this.httpClient.send(
          request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    } catch (IOException ex) {
      throw new EnvioTransitorioException(
          "Error de red enviando email Twilio de notificación " + notificacionId
              + ": " + ex.getMessage(),
          ex);
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
      throw new EnvioTransitorioException(
          "Envío Twilio interrumpido para notificación " + notificacionId, ex);
    }

    int status = response.statusCode();
    if (status >= 200 && status < 300) {
      return;
    }
    String detalle = response.body() == null ? "" : response.body();
    if (status == 429 || status >= 500) {
      throw new EnvioTransitorioException(
          "Twilio Email respondió error transitorio HTTP " + status
              + " para notificación " + notificacionId + ": " + detalle);
    }
    throw new EnvioPermanenteException(
        "Twilio Email rechazó el envío con HTTP " + status
            + " para notificación " + notificacionId + ": " + detalle);
  }
}
