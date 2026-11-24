package com.donatrack.servicionotificaciones.service.senders.Email;

import com.donatrack.servicionotificaciones.exceptions.EnvioPermanenteException;
import com.donatrack.servicionotificaciones.exceptions.EnvioTransitorioException;
import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Qualifier("EmailSendGridSender")
public final class EmailSendGridSender implements EmailSender {

  private static final Pattern EMAIL_ASCII_PATTERN =
      Pattern.compile("^[\\x21-\\x7E&&[^@]]+@[\\x21-\\x7E&&[^@]]+\\.[\\x21-\\x7E&&[^@]]+$");

  private final SendGrid sendGrid;
  private final Email emisor;
  private final boolean modoSimulado;
  private final Set<String> destinatariosReales;

  public EmailSendGridSender(String apiKey, String emisor) {
    this(apiKey, emisor, false, "");
  }

  @Autowired
  public EmailSendGridSender(
      @Value("${sendgrid.api-key}") String apiKey,
      @Value("${sendgrid.from-email}") String emisor,
      @Value("${sendgrid.modo-simulado:false}") boolean forzarModoSimulado,
      @Value("${sendgrid.destinatarios-reales:}") String destinatariosRealesCsv) {
    this(
        emisor,
        forzarModoSimulado || esApiKeySimulada(apiKey),
        (forzarModoSimulado || esApiKeySimulada(apiKey)) ? null : new SendGrid(apiKey),
        parsearDestinatarios(destinatariosRealesCsv));
  }

  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "Cliente SendGrid inyectado para pruebas unitarias.")
  EmailSendGridSender(
      String emisor,
      boolean modoSimulado,
      SendGrid sendGrid,
      Set<String> destinatariosReales) {
    this.emisor = new Email(emisor);
    this.modoSimulado = modoSimulado;
    this.sendGrid = sendGrid;
    this.destinatariosReales = Set.copyOf(destinatariosReales);
    if (this.modoSimulado) {
      log.warn(
          "SendGrid iniciado en modo simulado (API key dummy/vacía o modo-simulado=true); "
              + "los emails se registran sin llamada HTTP externa.");
    } else if (!this.destinatariosReales.isEmpty()) {
      log.info(
          "SendGrid activo con lista blanca de {} destinatario(s)/dominio(s) reales.",
          this.destinatariosReales.size());
    }
  }

  private static boolean esApiKeySimulada(String apiKey) {
    if (apiKey == null || apiKey.isBlank()) {
      return true;
    }
    String lower = apiKey.trim().toLowerCase(Locale.ROOT);
    return lower.startsWith("dummy") || lower.startsWith("tu_") || lower.startsWith("changeme");
  }

  public static Set<String> parsearDestinatarios(String csv) {
    if (csv == null || csv.isBlank()) {
      return Set.of();
    }
    return Arrays.stream(csv.split(","))
        .map(s -> s.trim().toLowerCase(Locale.ROOT))
        .filter(s -> !s.isBlank())
        .collect(Collectors.toUnmodifiableSet());
  }

  public static boolean coincideConListaBlanca(String email, Set<String> listaBlanca) {
    if (email == null || email.isBlank() || listaBlanca == null || listaBlanca.isEmpty()) {
      return false;
    }
    String normalizado = email.trim().toLowerCase(Locale.ROOT);
    for (String entrada : listaBlanca) {
      if (entrada.startsWith("@")) {
        if (normalizado.endsWith(entrada)) {
          return true;
        }
      } else if (normalizado.equals(entrada)) {
        return true;
      }
    }
    return false;
  }

  public static boolean esEmailAsciiValido(String email) {
    return email != null && EMAIL_ASCII_PATTERN.matcher(email.trim()).matches();
  }

  @Override
  public void enviar(String email, String mensaje, Long notificacionId) {
    if (this.modoSimulado) {
      log.debug(
          "SendGrid simulado: notificación {} registrada para {}",
          notificacionId,
          email);
      return;
    }

    if (!this.destinatariosReales.isEmpty()
        && !coincideConListaBlanca(email, this.destinatariosReales)) {
      log.debug(
          "SendGrid omitido (destinatario fuera de lista blanca): notificación {} para {}",
          notificacionId,
          email);
      return;
    }

    if (!esEmailAsciiValido(email)) {
      throw new EnvioPermanenteException(
          "Dirección de correo inválida o no ASCII para SendGrid: " + email);
    }

    Email receptor = new Email(email.trim());
    String asunto = "Nueva Notificación de DonaTrack";
    Content content = new Content("text/plain", mensaje);

    Mail mail = new Mail(emisor, asunto, receptor, content);
    if (notificacionId != null) {
      mail.addCustomArg("id_notificacion", notificacionId.toString());
    }

    Request request = new Request();
    request.setMethod(Method.POST);
    request.setEndpoint("mail/send");

    try {
      request.setBody(mail.build());
      Response res = this.sendGrid.api(request);
      int status = res.getStatusCode();

      if (status >= 200 && status < 300) {
        return;
      }
      if (status == 429 || status >= 500) {
        throw new EnvioTransitorioException(
            "SendGrid respondió error transitorio HTTP " + status
                + " para notificación " + notificacionId);
      }
      throw new EnvioPermanenteException(
          "SendGrid rechazó el envío con HTTP " + status
              + " para notificación " + notificacionId);
    } catch (IOException exception) {
      throw new EnvioTransitorioException(
          "Error de red enviando email de notificación " + notificacionId
              + ": " + exception.getMessage(),
          exception);
    }
  }
}
