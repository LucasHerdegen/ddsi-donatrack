package com.donatrack.servicionotificaciones.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.servicionotificaciones.domain.MedioDeContacto;
import com.donatrack.servicionotificaciones.domain.Notificacion;
import com.donatrack.servicionotificaciones.domain.TipoContacto;
import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificationRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.TipoUser;
import com.donatrack.servicionotificaciones.repositories.NotificacionRepository;
import com.donatrack.servicionotificaciones.repositories.UsuarioRepository;
import com.donatrack.servicionotificaciones.service.impl.UsuariosServiceImpl;
import com.donatrack.servicionotificaciones.service.notificadores.NotificacionEstrategias;
import com.donatrack.servicionotificaciones.service.notificadores.Notificador;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class NotificadorYUsuariosServiceTest {

  @Test
  void notificar_SinMedioDeContacto_GuardaNotificacionSinLanzarExcepcion() {
    NotificacionRepository repo = mock(NotificacionRepository.class);
    when(repo.save(any(Notificacion.class))).thenAnswer(inv -> {
      Notificacion n = inv.getArgument(0);
      n.setId(10L);
      return n;
    });

    Notificador notificador = new Notificador(List.of(), repo);
    Usuario usuario = new Usuario();
    usuario.setId(5L);

    Notificacion resultado = notificador.notificar("Tu entrega está en camino", usuario, "Entrega en camino");

    assertNotNull(resultado);
    assertEquals(10L, resultado.getId());
    verify(repo).save(any(Notificacion.class));
  }

  @Test
  void notificar_CuandoFallaEnvioExterno_ConservaNotificacionGuardada() {
    NotificacionRepository repo = mock(NotificacionRepository.class);
    when(repo.save(any(Notificacion.class))).thenAnswer(inv -> {
      Notificacion n = inv.getArgument(0);
      n.setId(11L);
      return n;
    });

    NotificacionEstrategias emailEstrategia = mock(NotificacionEstrategias.class);
    when(emailEstrategia.obtenerRegistro()).thenReturn(TipoContacto.EMAIL);
    doThrow(new RuntimeException("SendGrid caído"))
        .when(emailEstrategia).enviar(eq("test@example.com"), any(), eq(11L));

    Notificador notificador = new Notificador(List.of(emailEstrategia), repo);
    Usuario usuario = new Usuario();
    usuario.setId(7L);
    usuario.getGestorContactos().agregarMedioDeContacto(
        new MedioDeContacto("test@example.com", TipoContacto.EMAIL, true));

    Notificacion resultado = notificador.notificar("Entrega confirmada", usuario, "Entrega confirmada");

    assertNotNull(resultado);
    assertEquals(11L, resultado.getId());
    verify(repo).save(any(Notificacion.class));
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
}
