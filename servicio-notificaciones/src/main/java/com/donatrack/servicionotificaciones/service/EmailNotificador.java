package com.donatrack.servicionotificaciones.service;
import com.donatrack.servicionotificaciones.domain.Notificacion;
import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.sendgrid.*;

@Service
public class EmailNotificador implements Notificador {
        private final String apiKey;
        private final String myEmail;

        public EmailNotificador(
                @Value("${sendgrid.api-key}")
                String apiKey,
                @Value("${sendgrid.from-email}")
                String myEmail) {
            this.apiKey = apiKey;
            this.myEmail = myEmail;
        }

        @Override
        public void enviar(Notificacion notificacion) {

            try{

                Email from=new Email(myEmail);
                Email recipient=new Email(notificacion.getDestinatario().getMedio());
                String subject = "Notificación";

                Content content=new Content("text/plain",notificacion.getMensaje());

                Mail mail=new Mail(from,subject,recipient,content);

                SendGrid sg=new SendGrid(apiKey);

                Request request=new Request();

                request.setMethod(Method.POST);
                request.setEndpoint("mail/send");
                request.setBody(mail.build());

                sg.api(request);

            }catch(Exception e)
            {
                throw new RuntimeException(e);
            }
        }
}
