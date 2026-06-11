package com.donatrack.servicionotificaciones.service.senders.SMS;

import com.donatrack.servicionotificaciones.domain.Mensaje;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

@Component
@Qualifier("SMSTwilioSender")
public final class SMSTwillioSender implements SMSSender {
  private final PhoneNumber emisor;
  private final UriComponents callback;

  public SMSTwillioSender(@Value("${twilio.phone-number}") String emisor, @Value("${twilio.callback}") String callback) {
    this.emisor = new PhoneNumber(emisor);
    this.callback = UriComponentsBuilder
        .fromUriString(callback)
        .path("/{idNotificacion}")
        .encode()
        .build();
  }

  @Override
  public void enviar(String telefono, Mensaje mensaje, Long notificacionId) {
    PhoneNumber receptor = new PhoneNumber(telefono);
    Message
        .creator(receptor, emisor, mensaje.getContenido())
        .setStatusCallback(
            this.callback.expand(notificacionId.toString()).toUri()
        ).create();
  }
}
