package com.donatrack.servicionotificaciones.service.senders.Email;

import com.donatrack.servicionotificaciones.domain.Mensaje;
import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Qualifier("EmailSendGridSender")
public final class EmailSendGridSender implements EmailSender {
  private final SendGrid sendGrid;
  private final Email emisor;

  public EmailSendGridSender(@Value("${sendgrid.api-key}") String apiKey,
                             @Value("${sendgrid.from-email}") String emisor) {
    this.emisor = new Email(emisor);
    this.sendGrid = new SendGrid(apiKey);
  }

  @Override
  public void enviar(String email, Mensaje mensaje, Long notificacionId) {
    Email receptor = new Email(email);

    Content content = new Content("text/plain", mensaje.getContenido());

    Mail mail = new Mail(emisor, mensaje.getTitulo(), receptor, content);
    mail.addCustomArg("id_notificacion", notificacionId.toString());

    Request request = new Request();

    request.setMethod(Method.POST);
    request.setEndpoint("mail/send");

    try {
      request.setBody(mail.build());

      Response res = this.sendGrid.api(request);

      if (res.getStatusCode() != 202) { // TODO: Esto deberia ser handleado adecuadamente con su propia excepción
        System.out.print("No se pudo enviar correctamente la peticion de mail");
      }

    } catch (IOException exception) { // TODO: Esto deberia ser handleado adecuadamente con su propia excepción
      System.out.print("Ocurrio un error a la hora de enviar un mail " + exception.getMessage());
    }
  }
}
