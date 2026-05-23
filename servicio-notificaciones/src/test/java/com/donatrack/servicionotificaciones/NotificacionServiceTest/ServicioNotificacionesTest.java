package com.donatrack.servicionotificaciones.NotificacionServiceTest;
import com.donatrack.servicionotificaciones.domain.MedioDeContacto;
import com.donatrack.servicionotificaciones.domain.Notificacion;
import com.donatrack.servicionotificaciones.domain.TipoContacto;

import com.donatrack.servicionotificaciones.service.EmailNotificador;
import com.donatrack.servicionotificaciones.service.ServicioNotificaciones;
import com.donatrack.servicionotificaciones.service.SmsNotificador;
import com.donatrack.servicionotificaciones.service.WhatsAppNotificador;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)

public class ServicioNotificacionesTest {
    @Mock
    private EmailNotificador emailNotificador;

    @Mock
    private WhatsAppNotificador whatsAppNotificador;

    @Mock
    private SmsNotificador smsNotificador;

    @InjectMocks
    private ServicioNotificaciones servicioNotificaciones;

    @Test
    void deberiaUsarEmailNotificador() {

        MedioDeContacto medio =
                new MedioDeContacto(
                        "test@gmail.com",
                        TipoContacto.EMAIL
                );

        Notificacion notificacion =
                new Notificacion(
                        medio,
                        "Hola Email",
                        false
                );

        servicioNotificaciones.notificar(notificacion);

        verify(emailNotificador)
                .enviar(notificacion);

        verify(whatsAppNotificador, never())
                .enviar(any());

        verify(smsNotificador, never())
                .enviar(any());
    }

    @Test
    void deberiaUsarWhatsAppNotificador() {

        MedioDeContacto medio =
                new MedioDeContacto(
                        "+5491112345678",
                        TipoContacto.WHATSAPP
                );

        Notificacion notificacion =
                new Notificacion(
                        medio,
                        "Hola WhatsApp",
                        false
                );

        servicioNotificaciones.notificar(notificacion);

        verify(whatsAppNotificador)
                .enviar(notificacion);

        verify(emailNotificador, never())
                .enviar(any());

        verify(smsNotificador, never())
                .enviar(any());
    }

    @Test
    void deberiaUsarSmsNotificador() {

        MedioDeContacto medio =
                new MedioDeContacto(
                        "+5491112345678",
                        TipoContacto.TELEFONO
                );

        Notificacion notificacion =
                new Notificacion(
                        medio,
                        "Hola SMS",
                        false
                );

        servicioNotificaciones.notificar(notificacion);

        verify(smsNotificador)
                .enviar(notificacion);

        verify(emailNotificador, never())
                .enviar(any());

        verify(whatsAppNotificador, never())
                .enviar(any());
    }
}
