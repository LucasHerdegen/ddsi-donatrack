package com.donatrack.servicionotificaciones.service;

import com.donatrack.servicionotificaciones.domain.Notificacion;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

@Service
public class WhatsAppNotificador implements Notificador {
    private final String myWhatsappNumber;

    public WhatsAppNotificador(@Value("${twilio.whatsapp-number}")
                               String myWhatsappNumber) {
        this.myWhatsappNumber = myWhatsappNumber;
    }

    @Override
    public void enviar(Notificacion notificacion) {

        Message.creator
                        (new PhoneNumber("whatsapp:" + notificacion.getDestinatario().getMedio()),
                                new PhoneNumber("whatsapp:" + myWhatsappNumber),
                                notificacion.getMensaje())
                .create();

    }
}