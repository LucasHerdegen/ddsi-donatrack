package com.donatrack.servicionotificaciones.service;

import com.donatrack.servicionotificaciones.domain.Notificacion;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

@Service
public class SmsNotificador implements Notificador {
    private final String myNumber;
    public SmsNotificador (@Value("${twilio.phone-number}")
                           String myNumber){
        this.myNumber=myNumber;
    }
    @Override
    public void enviar(Notificacion notificacion) {

        Message.creator
                        (new PhoneNumber(notificacion.getDestinatario().getMedio()),
                                new PhoneNumber(myNumber),
                                notificacion.getMensaje())
                .create();
    }
}