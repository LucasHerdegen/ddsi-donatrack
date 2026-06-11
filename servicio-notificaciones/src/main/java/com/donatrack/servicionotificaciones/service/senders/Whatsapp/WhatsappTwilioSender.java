package com.donatrack.servicionotificaciones.service.senders.Whatsapp;

import com.donatrack.servicionotificaciones.domain.Mensaje;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

@Component
@Qualifier("WhatsappTwilioSender")
public final class WhatsappTwilioSender implements WhatsappSender {
  private final PhoneNumber emisor;
  private final UriComponents callback;

  public WhatsappTwilioSender(@Value("${twilio.whatsapp-number}") String number, @Value("${twilio.callback}") String callback) {
    this.emisor = new PhoneNumber("whatsapp:" + number);
    this.callback = UriComponentsBuilder
        .fromUriString(callback)
        .path("/{idNotificacion}")
        .encode()
        .build();
  }

  @Override
  public void enviar(String telefono, Mensaje mensaje, Long notificacionId) {
    PhoneNumber receptor = new PhoneNumber("whatsapp:" + telefono);

    Message
        .creator(receptor, this.emisor, mensaje.getContenido())
        .setStatusCallback(
            this.callback.expand(notificacionId.toString()).toUri()
        )
        .create();
  }
}
