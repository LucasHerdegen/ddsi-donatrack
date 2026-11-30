package com.donatrack.servicionotificaciones.service.senders.Email;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.donatrack.servicionotificaciones.exceptions.EnvioPermanenteException;
import com.donatrack.servicionotificaciones.exceptions.EnvioTransitorioException;
import com.donatrack.servicionotificaciones.service.notificadores.EmailEstrategia;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EmailTwilioSenderTest {

  private static final String SID = "sid-de-prueba";
  private static final String TOKEN = "token-de-prueba";

  private HttpServer server;
  private final AtomicInteger llamadas = new AtomicInteger();
  private final AtomicReference<String> cuerpoRecibido = new AtomicReference<>();
  private final AtomicReference<String> authRecibida = new AtomicReference<>();

  @AfterEach
  void detener() {
    if (server != null) {
      server.stop(0);
    }
  }

  private String levantarServidor(int status) throws IOException {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/v1/Emails", exchange -> {
      llamadas.incrementAndGet();
      authRecibida.set(exchange.getRequestHeaders().getFirst("Authorization"));
      cuerpoRecibido.set(
          new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
      byte[] respuesta = "{\"id\":\"comms_operation_test\"}".getBytes(StandardCharsets.UTF_8);
      exchange.sendResponseHeaders(status, respuesta.length);
      try (OutputStream os = exchange.getResponseBody()) {
        os.write(respuesta);
      }
    });
    server.start();
    return "http://127.0.0.1:" + server.getAddress().getPort() + "/v1/Emails";
  }

  @Test
  @DisplayName("HTTP 202 de Twilio Email completa el envío con remitente @twilio.email por defecto")
  void enviar_Respuesta202_EnviaConRemitentePorDefecto() throws IOException {
    String url = levantarServidor(202);
    EmailTwilioSender sender = new EmailTwilioSender(SID, TOKEN, "", "DonaTrack", url);

    assertThatCode(() -> sender.enviar("destino@frba.utn.edu.ar", "Hola", 1L))
        .doesNotThrowAnyException();

    assertThat(llamadas.get()).isEqualTo(1);
    assertThat(authRecibida.get()).startsWith("Basic ");
    assertThat(cuerpoRecibido.get())
        .contains(SID + "@twilio.email")
        .contains("destino@frba.utn.edu.ar")
        .contains("\"html\":\"<p>Hola</p>\"")
        .contains("\"text\":\"Hola\"");
  }

  @Test
  @DisplayName("HTTP 429 o 5xx lanza EnvioTransitorioException para reintento en Outbox")
  void enviar_Error503_LanzaTransitorio() throws IOException {
    String url = levantarServidor(503);
    EmailTwilioSender sender = new EmailTwilioSender(SID, TOKEN, "", "DonaTrack", url);

    assertThatThrownBy(() -> sender.enviar("destino@example.com", "Hola", 2L))
        .isInstanceOf(EnvioTransitorioException.class);
  }

  @Test
  @DisplayName("HTTP 4xx lanza EnvioPermanenteException sin reintentos inútiles")
  void enviar_Error401_LanzaPermanente() throws IOException {
    String url = levantarServidor(401);
    EmailTwilioSender sender = new EmailTwilioSender(SID, TOKEN, "", "DonaTrack", url);

    assertThatThrownBy(() -> sender.enviar("destino@example.com", "Hola", 3L))
        .isInstanceOf(EnvioPermanenteException.class)
        .hasMessageContaining("401");
  }

  @Test
  @DisplayName("Email no ASCII lanza EnvioPermanenteException sin llamada HTTP")
  void enviar_EmailNoAscii_NoLlamaApi() throws IOException {
    String url = levantarServidor(202);
    EmailTwilioSender sender = new EmailTwilioSender(SID, TOKEN, "", "DonaTrack", url);

    assertThatThrownBy(() -> sender.enviar("benjamíncastro@yahoo.com", "Hola", 4L))
        .isInstanceOf(EnvioPermanenteException.class);
    assertThat(llamadas.get()).isZero();
  }

  @Test
  @DisplayName("Credenciales dummy activan modo simulado sin llamada HTTP")
  void enviar_CredencialesDummy_ModoSimulado() throws IOException {
    String url = levantarServidor(202);
    EmailTwilioSender sender = new EmailTwilioSender(
        "dummy-twilio-account-sid", "dummy-twilio-auth-token", "", "DonaTrack", url);

    assertThatCode(() -> sender.enviar("destino@example.com", "Hola", 5L))
        .doesNotThrowAnyException();
    assertThat(llamadas.get()).isZero();
  }

  @Test
  @DisplayName("Remitente explícito tiene prioridad sobre el derivado del Account SID")
  void resolverRemitente_Explicito() {
    assertThat(EmailTwilioSender.resolverRemitente(" avisos@donatrack.org ", SID))
        .isEqualTo("avisos@donatrack.org");
    assertThat(EmailTwilioSender.resolverRemitente("", SID))
        .isEqualTo(SID + "@twilio.email");
  }

  @Test
  @DisplayName("EmailEstrategia usa Twilio cuando el proveedor configurado es 'twilio'")
  void emailEstrategia_SeleccionaProveedor() {
    EmailSender sendGrid = (email, mensaje, id) -> { };
    EmailSender twilio = (email, mensaje, id) -> { };

    assertThat(new EmailEstrategia(sendGrid, twilio, " Twilio ").getSender()).isSameAs(twilio);
    assertThat(new EmailEstrategia(sendGrid, twilio, "sendgrid").getSender()).isSameAs(sendGrid);
    assertThat(new EmailEstrategia(sendGrid, twilio, null).getSender()).isSameAs(sendGrid);
  }
}
