package com.donatrack.servicionotificaciones.service;

import com.donatrack.servicionotificaciones.domain.Notificacion;
import com.donatrack.servicionotificaciones.domain.TipoContacto;
import org.springframework.stereotype.Service;

@Service
public class ServicioNotificaciones {

    private final EmailNotificador emailNotificador;
    private final WhatsAppNotificador WhatsAppNotificador;
    private final smsNotificador smsNotificador;

    public ServicioNotificaciones(
            EmailNotificador emailNotificador,
            WhatsAppNotificador WhatsAppNotificador,
            smsNotificador smsNotificador
    ) {
        this.emailNotificador = emailNotificador;
        this.WhatsAppNotificador = WhatsAppNotificador;
        this.smsNotificador = smsNotificador;
    }

    public void notificar(Notificacion notificacion) {

        TipoContacto tipo =
                notificacion.getDestinatario().getTipo();

        switch (tipo) {

            case EMAIL ->
                    emailNotificador.enviar(notificacion);//enviar(notificacion.getDestinatario().getMedio(),notificacion.getDestinatario().getTipo())

            case WHATSAPP ->
                    WhatsAppNotificador.enviar(notificacion);

            case TELEFONO ->
                    smsNotificador.enviar(notificacion);
        }
    }
}
