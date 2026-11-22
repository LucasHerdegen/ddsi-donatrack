package com.donatrack.servicionotificaciones.service.senders.Email;

import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Qualifier("EmailSendGridSender")
public final class EmailSendGridSender implements EmailSender {

  private final SendGrid sendGrid;
  private final Email emisor;

  public EmailSendGridSender(
      @Value("${sendgrid.api-key}") String apiKey,
      @Value("${sendgrid.from-email}") String emisor) {
    this.emisor = new Email(emisor);
    this.sendGrid = new SendGrid(apiKey);
  }

  @Override
  public void enviar(String email, String mensaje, Long notificacionId) {
    Email receptor = new Email(email);
    String asunto = "Nueva Notificación de DonaTrack";
    Content content = new Content("text/plain", mensaje);

    Mail mail = new Mail(emisor, asunto, receptor, content);
    mail.addCustomArg("id_notificacion", notificacionId.toString());

    Request request = new Request();
    request.setMethod(Method.POST);
    request.setEndpoint("mail/send");

    try {
      request.setBody(mail.build());
      Response res = this.sendGrid.api(request);

      if (res.getStatusCode() != 202) {
        log.warn(
            "SendGrid respondió HTTP {} al enviar notificación {} a {}",
            res.getStatusCode(),
            notificacionId,
            email);
      }
    } catch (IOException exception) {
      log.warn(
          "Error de red enviando email de notificación {} a {}: {}",
          notificacionId,
          email,
          exception.getMessage());
    }
  }
}
