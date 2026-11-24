package com.donatrack.servicionotificaciones.events.listeners;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.donatrack.servicionotificaciones.domain.TipoContacto;
import com.donatrack.servicionotificaciones.dto.medios.DonanteContactoActualizadoRequest;
import com.donatrack.servicionotificaciones.dto.medios.MedioContactoRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificationRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.TipoUser;
import com.donatrack.servicionotificaciones.events.UsuarioRegistradoEvent;
import com.donatrack.servicionotificaciones.service.impl.UsuariosServiceImpl;
import com.donatrack.servicionotificaciones.service.interfaces.MediosContactoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NotificacionListenerTest {

  private UsuariosServiceImpl usuariosService;
  private MediosContactoService mediosContactoService;
  private NotificacionListener listener;

  @BeforeEach
  void setUp() {
    usuariosService = mock(UsuariosServiceImpl.class);
    mediosContactoService = mock(MediosContactoService.class);
    listener = new NotificacionListener(usuariosService, mediosContactoService);
  }

  @Test
  @DisplayName("Happy Path: onUsuarioRegistrado sincroniza email como medio predeterminado")
  void onUsuarioRegistrado_SincronizaEmailEnMediosContacto() {
    UsuarioRegistradoEvent evento =
        new UsuarioRegistradoEvent(42L, "nuevo.donante@mail.com", "DONANTE");

    listener.onUsuarioRegistrado(evento);

    verify(mediosContactoService).sincronizarContactos(
        eq(42L), eq("nuevo.donante@mail.com"), isNull());
  }

  @Test
  @DisplayName("Payload nulo o sin ID en onUsuarioRegistrado no invoca sincronizacion")
  void onUsuarioRegistrado_PayloadInvalido_NoInvocaServicio() {
    listener.onUsuarioRegistrado(null);
    listener.onUsuarioRegistrado(new UsuarioRegistradoEvent(null, "sin.id@mail.com", "DONANTE"));

    verifyNoInteractions(mediosContactoService);
  }

  @Test
  @DisplayName("Aislamiento de error: excepcion en sincronizacion no se propaga al broker")
  void onUsuarioRegistrado_ExcepcionAislada_NoRelanza() {
    UsuarioRegistradoEvent evento =
        new UsuarioRegistradoEvent(99L, "error@mail.com", "DONANTE");
    doThrow(new RuntimeException("Fallo de conexion"))
        .when(mediosContactoService)
        .sincronizarContactos(eq(99L), eq("error@mail.com"), isNull());

    assertDoesNotThrow(() -> listener.onUsuarioRegistrado(evento));
  }

  @Test
  @DisplayName("Happy Path: onDonanteContactoActualizado delega en mediosContactoService")
  void onDonanteContactoActualizado_DelegaCorrectamente() {
    DonanteContactoActualizadoRequest request =
        new DonanteContactoActualizadoRequest(15L, "actualizado@mail.com", "+541155554321");

    listener.onDonanteContactoActualizado(request);

    verify(mediosContactoService).sincronizarContactos(
        15L, "actualizado@mail.com", "+541155554321");
  }

  @Test
  @DisplayName("onDonanteContactoActualizado con request nulo o sin idUsuario no invoca servicio")
  void onDonanteContactoActualizado_Invalido_NoInvoca() {
    listener.onDonanteContactoActualizado(null);
    listener.onDonanteContactoActualizado(
        new DonanteContactoActualizadoRequest(null, "a@b.com", null));

    verifyNoInteractions(mediosContactoService);
  }

  @Test
  @DisplayName("Happy Path: onNuevaNotificacion crea medios presentes y delega")
  void onNuevaNotificacion_CreaMedios() {
    NotificationRequest request = new NotificationRequest(
        20L,
        TipoUser.DONANTE,
        "¡Bienvenido!",
        "donante@mail.com",
        "+541155551234",
        false);

    listener.onNuevaNotificacion(request);

    verify(mediosContactoService).crear(
        new MedioContactoRequest(20L, "donante@mail.com", TipoContacto.EMAIL, true));
    verify(mediosContactoService).crear(
        new MedioContactoRequest(20L, "+541155551234", TipoContacto.WHATSAPP, false));
    verify(usuariosService).notificar(request);
  }

  @Test
  @DisplayName("onNuevaNotificacion omite creacion de medios vacios o nulos")
  void onNuevaNotificacion_SinMedios_SoloNotifica() {
    NotificationRequest request = new NotificationRequest(
        20L,
        TipoUser.DONANTE,
        "Mensaje simple",
        null,
        "",
        false);

    listener.onNuevaNotificacion(request);

    verify(mediosContactoService, never()).crear(any(MedioContactoRequest.class));
    verify(usuariosService).notificar(request);
  }
}
