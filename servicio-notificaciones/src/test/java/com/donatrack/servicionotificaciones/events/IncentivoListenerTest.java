package com.donatrack.servicionotificaciones.events;

import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionInsignia;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionMisionRequest;
import com.donatrack.servicionotificaciones.events.listeners.IncentivoListener;
import com.donatrack.servicionotificaciones.exceptions.UsuarioNullException;
import com.donatrack.servicionotificaciones.service.ServiceNotificacionN8n;
import com.donatrack.servicionotificaciones.service.interfaces.IncentivosService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.ResourceAccessException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class IncentivoListenerTest {

  @Mock
  private IncentivosService service;

  @Mock
  private ServiceNotificacionN8n serviceNotificacionN8n;

  @InjectMocks
  private IncentivoListener listener;

  private NotificacionInsignia insignia;

  @BeforeEach
  void setUp() {
    insignia = new NotificacionInsignia();
    insignia.setIdUsuario(7L);
    insignia.setNombreDonante("Valentina García");
    insignia.setNombreInsignia("Hábil Donador");
  }

  @Test
  @DisplayName("Una insignia se notifica al donante y además se publica en la red social")
  void insigniaNotificaYPublica() {
    listener.recibirInsignia(insignia);

    verify(service).notificarInsignia(insignia);
    verify(serviceNotificacionN8n).publicar(insignia);
  }

  @Test
  @DisplayName("Si n8n no responde, la notificación al donante igual sale y el listener no falla")
  void n8nCaidoNoRompeLaNotificacion() {
    doThrow(new ResourceAccessException("n8n caído")).when(serviceNotificacionN8n).publicar(insignia);

    assertDoesNotThrow(() -> listener.recibirInsignia(insignia));
    verify(service).notificarInsignia(insignia);
  }

  @Test
  @DisplayName("Si la notificación falla, la publicación igual se intenta")
  void notificacionFallidaNoImpidePublicar() {
    doThrow(new UsuarioNullException("sin usuario")).when(service).notificarInsignia(insignia);

    assertDoesNotThrow(() -> listener.recibirInsignia(insignia));
    verify(serviceNotificacionN8n).publicar(insignia);
  }

  @Test
  @DisplayName("Una misión de un usuario inexistente no se reencola en loop")
  void misionSinUsuarioNoSeReintenta() {
    NotificacionMisionRequest mision = new NotificacionMisionRequest();
    mision.setIdUsuario(99L);
    mision.setMision("Gran Aporte");
    doThrow(new UsuarioNullException("sin usuario")).when(service).notificarMisionCumplida(mision);

    assertDoesNotThrow(() -> listener.recibirMisionCumplida(mision));
  }
}
