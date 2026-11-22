package com.donatrack.servicionotificaciones.events;

import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionInsignia;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionMisionRequest;
import com.donatrack.servicionotificaciones.events.listeners.IncentivoListener;
import com.donatrack.servicionotificaciones.exceptions.UsuarioNullException;
import com.donatrack.servicionotificaciones.service.interfaces.IncentivosService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class IncentivoListenerTest {

  @Mock
  private IncentivosService service;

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
  @DisplayName("Una insignia se notifica al donante")
  void insigniaSeNotificaAlDonante() {
    listener.recibirInsignia(insignia);

    verify(service).notificarInsignia(insignia);
  }

  @Test
  @DisplayName("Si la notificación de la insignia falla, el listener no falla ni reencola")
  void notificacionFallidaNoRompeElListener() {
    doThrow(new UsuarioNullException("sin usuario")).when(service).notificarInsignia(insignia);

    assertDoesNotThrow(() -> listener.recibirInsignia(insignia));
    verify(service).notificarInsignia(insignia);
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
