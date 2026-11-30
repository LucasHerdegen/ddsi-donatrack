package com.donatrack.servicionotificaciones.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.servicionotificaciones.domain.MedioDeContacto;
import com.donatrack.servicionotificaciones.domain.Notificacion;
import com.donatrack.servicionotificaciones.domain.OutboxNotificacion;
import com.donatrack.servicionotificaciones.domain.TipoContacto;
import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionInsignia;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificationRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.TipoUser;
import com.donatrack.servicionotificaciones.repositories.NotificacionRepository;
import com.donatrack.servicionotificaciones.repositories.OutboxNotificacionRepository;
import com.donatrack.servicionotificaciones.repositories.UsuarioRepository;
import com.donatrack.servicionotificaciones.service.impl.IncentivosServiceImpl;
import com.donatrack.servicionotificaciones.service.impl.UsuariosServiceImpl;
import com.donatrack.servicionotificaciones.service.notificadores.Notificador;
import com.donatrack.servicionotificaciones.service.notificadores.NotificadorImpl;
import com.donatrack.servicionotificaciones.service.senders.Email.EmailSendGridSender;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class NotificadorYUsuariosServiceTest {

  @Test
  void notificar_SinMedioDeContacto_GuardaNotificacionSinLanzarExcepcion() {
    NotificacionRepository repo = mock(NotificacionRepository.class);
    OutboxNotificacionRepository outboxRepo = mock(OutboxNotificacionRepository.class);
    when(repo.save(any(Notificacion.class))).thenAnswer(inv -> {
      Notificacion n = inv.getArgument(0);
      n.setId(10L);
      return n;
    });

    Notificador notificador = new NotificadorImpl(repo, outboxRepo);
    Usuario usuario = new Usuario();
    usuario.setId(5L);

    Notificacion resultado = notificador.notificar(
        "Tu entrega está en camino",
        usuario,
        "Entrega en camino");

    assertNotNull(resultado);
    assertEquals(10L, resultado.getId());
    verify(repo).save(any(Notificacion.class));
    verify(outboxRepo, never()).save(any(OutboxNotificacion.class));
  }

  @Test
  void notificar_CuandoTieneMedioExterno_EncolaEnOutbox() {
    NotificacionRepository repo = mock(NotificacionRepository.class);
    OutboxNotificacionRepository outboxRepo = mock(OutboxNotificacionRepository.class);
    when(repo.save(any(Notificacion.class))).thenAnswer(inv -> {
      Notificacion n = inv.getArgument(0);
      n.setId(11L);
      return n;
    });

    Notificador notificador = new NotificadorImpl(repo, outboxRepo);
    Usuario usuario = new Usuario();
    usuario.setId(7L);
    usuario.getGestorContactos().agregarMedioDeContacto(
        new MedioDeContacto("test@example.com", TipoContacto.EMAIL, true));

    Notificacion resultado = notificador.notificar(
        "Entrega confirmada",
        usuario,
        "Entrega confirmada");

    assertNotNull(resultado);
    assertEquals(11L, resultado.getId());
    verify(repo).save(any(Notificacion.class));
    verify(outboxRepo).save(any(OutboxNotificacion.class));
  }

  @Test
  void usuariosService_CreaUsuarioSiNoExisteYAsignaTituloSegunSituacion() {
    UsuarioRepository usuarioRepo = mock(UsuarioRepository.class);
    Notificador notificador = mock(Notificador.class);
    when(usuarioRepo.findById(TipoUser.ENTIDAD_BENEFICIARIA, 99L)).thenReturn(Optional.empty());
    when(usuarioRepo.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

    UsuariosServiceImpl service = new UsuariosServiceImpl(notificador, usuarioRepo);
    service.notificar(new NotificationRequest(
        99L, TipoUser.ENTIDAD_BENEFICIARIA, "No se pudo completar la entrega programada. Motivo: Cerrado"));

    ArgumentCaptor<Usuario> usuarioCaptor = ArgumentCaptor.forClass(Usuario.class);
    verify(usuarioRepo).save(usuarioCaptor.capture());
    assertEquals(99L, usuarioCaptor.getValue().getId());

    verify(notificador).notificar(
        eq("No se pudo completar la entrega programada. Motivo: Cerrado"),
        any(Usuario.class),
        eq("Problema con la entrega")
    );
  }

  @Test
  void usuariosService_ResuelveTituloBienvenidaParaAltaCsv() {
    UsuarioRepository usuarioRepo = mock(UsuarioRepository.class);
    Notificador notificador = mock(Notificador.class);
    Usuario usuario = new Usuario();
    usuario.setId(21L);
    when(usuarioRepo.findById(TipoUser.DONANTE, 21L)).thenReturn(Optional.of(usuario));

    UsuariosServiceImpl service = new UsuariosServiceImpl(notificador, usuarioRepo);
    String mensaje = "¡Bienvenido a DonaTrack! Tu cuenta fue creada. Tu contraseña temporal es: abc12345";
    service.notificar(new NotificationRequest(21L, TipoUser.DONANTE, mensaje));

    verify(notificador).notificar(
        eq(mensaje),
        eq(usuario),
        eq("¡Bienvenido a DonaTrack!"));
  }

  @Test
  void notificar_OrigenMasivoSinListaBlanca_GuardaEnPanelSinEncolarOutbox() {
    NotificacionRepository repo = mock(NotificacionRepository.class);
    OutboxNotificacionRepository outboxRepo = mock(OutboxNotificacionRepository.class);
    when(repo.save(any(Notificacion.class))).thenAnswer(inv -> {
      Notificacion n = inv.getArgument(0);
      n.setId(12L);
      return n;
    });

    Notificador notificador = new NotificadorImpl(repo, outboxRepo, true, "demo@real.org");
    Usuario usuario = new Usuario();
    usuario.setId(70L);
    usuario.getGestorContactos().agregarMedioDeContacto(
        new MedioDeContacto("ficticio@yahoo.com", TipoContacto.EMAIL, true));

    Notificacion resultado = notificador.notificar(
        "¡Bienvenido a DonaTrack!", usuario, "¡Bienvenido a DonaTrack!", true);

    assertNotNull(resultado);
    verify(repo).save(any(Notificacion.class));
    verify(outboxRepo, never()).save(any(OutboxNotificacion.class));
  }

  @Test
  void notificar_OrigenMasivoEnListaBlanca_EncolaEnOutbox() {
    NotificacionRepository repo = mock(NotificacionRepository.class);
    OutboxNotificacionRepository outboxRepo = mock(OutboxNotificacionRepository.class);
    when(repo.save(any(Notificacion.class))).thenAnswer(inv -> {
      Notificacion n = inv.getArgument(0);
      n.setId(13L);
      return n;
    });

    Notificador notificador = new NotificadorImpl(repo, outboxRepo, true, "demo@real.org");
    Usuario usuario = new Usuario();
    usuario.setId(71L);
    usuario.getGestorContactos().agregarMedioDeContacto(
        new MedioDeContacto("demo@real.org", TipoContacto.EMAIL, true));

    Notificacion resultado = notificador.notificar(
        "¡Bienvenido a DonaTrack!", usuario, "¡Bienvenido a DonaTrack!", true);

    assertNotNull(resultado);
    verify(repo).save(any(Notificacion.class));
    verify(outboxRepo).save(any(OutboxNotificacion.class));
  }

  @Test
  void emailSendGridSender_ConApiKeyDummyOperaEnModoSimuladoSinErrores() {
    EmailSendGridSender sender = new EmailSendGridSender(
        "dummy-sendgrid-api-key", "notificaciones@donatrack.org");
    sender.enviar("nuevo@donatrack.org", "Mensaje de prueba", 101L);
    assertNotNull(sender);
  }

  @Test
  void incentivosService_NotificarInsigniaIncluyeUrlPublicacionCuandoExiste() {
    UsuarioRepository usuarioRepo = mock(UsuarioRepository.class);
    Notificador notificador = mock(Notificador.class);
    Usuario usuario = new Usuario();
    usuario.setId(7L);
    when(usuarioRepo.findById(TipoUser.DONANTE, 7L)).thenReturn(Optional.of(usuario));

    NotificacionInsignia dto = new NotificacionInsignia();
    dto.setIdUsuario(7L);
    dto.setNombreInsignia("Hábil Donador");
    dto.setUrlPublicacion("https://mastodon.social/@donatrack/123456");

    IncentivosServiceImpl service = new IncentivosServiceImpl(notificador, usuarioRepo);
    service.notificarInsignia(dto);

    verify(notificador).notificar(
        eq("Felicidades conseguiste una nueva insignia: Hábil Donador"
            + "\nMirá tu publicación en Mastodon: https://mastodon.social/@donatrack/123456"),
        eq(usuario),
        eq("Nueva insignia"));
  }

  @Test
  void incentivosService_NotificarInsigniaSinUrlMantieneMensajeBase() {
    UsuarioRepository usuarioRepo = mock(UsuarioRepository.class);
    Notificador notificador = mock(Notificador.class);
    Usuario usuario = new Usuario();
    usuario.setId(8L);
    when(usuarioRepo.findById(TipoUser.DONANTE, 8L)).thenReturn(Optional.of(usuario));

    NotificacionInsignia dto = new NotificacionInsignia();
    dto.setIdUsuario(8L);
    dto.setNombreInsignia("Primera Donación");

    IncentivosServiceImpl service = new IncentivosServiceImpl(notificador, usuarioRepo);
    service.notificarInsignia(dto);

    verify(notificador).notificar(
        eq("Felicidades conseguiste una nueva insignia: Primera Donación"),
        eq(usuario),
        eq("Nueva insignia"));
  }

  @Test
  void usuariosService_NotificarAdminBroadcast_NotificaATodosLosAdministradores() {
    UsuarioRepository usuarioRepo = mock(UsuarioRepository.class);
    Notificador notificador = mock(Notificador.class);
    Usuario admin1 = new Usuario();
    admin1.setId(1L);
    admin1.setRol("ADMIN");
    Usuario admin2 = new Usuario();
    admin2.setId(2L);
    admin2.setRol("ADMIN");
    when(usuarioRepo.findAdministradores()).thenReturn(List.of(admin1, admin2));

    UsuariosServiceImpl service = new UsuariosServiceImpl(notificador, usuarioRepo);
    String mensaje =
        "Incidente en entrega de donación #13. Motivo: Cerrado. Quedó señalada para regresar.";
    service.notificar(new NotificationRequest(null, TipoUser.ADMIN, mensaje));

    verify(notificador).notificar(eq(mensaje), eq(admin1), eq("Problema con la entrega"));
    verify(notificador).notificar(eq(mensaje), eq(admin2), eq("Problema con la entrega"));
  }

  @Test
  void usuariosService_NotificarAdminSinAdministradores_NoLanzaExcepcion() {
    UsuarioRepository usuarioRepo = mock(UsuarioRepository.class);
    Notificador notificador = mock(Notificador.class);
    when(usuarioRepo.findAdministradores()).thenReturn(List.of());

    UsuariosServiceImpl service = new UsuariosServiceImpl(notificador, usuarioRepo);
    service.notificar(new NotificationRequest(null, TipoUser.ADMIN, "Incidente en entrega #13"));

    verify(notificador, never()).notificar(any(), any(), any());
  }
}
