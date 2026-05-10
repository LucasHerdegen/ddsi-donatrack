package com.donatrack.servicionotificaciones.service;

import com.donatrack.servicionotificaciones.domain.Notificacion;
import org.springframework.stereotype.Service;

@Service
public class WhatsAppNotificador implements Notificador {

    @Override
    public void enviar(Notificacion notificacion) {

        System.out.println("WhatsApp enviado a: "
                + notificacion.getDestinatario().getMedio());

        System.out.println("Mensaje: "
                + notificacion.getMensaje());

        notificacion.completar();
    }
}