package com.donatrack.servicionotificaciones.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.servicionotificaciones.domain.MedioDeContacto;
import com.donatrack.servicionotificaciones.domain.Notificacion;
import com.donatrack.servicionotificaciones.domain.OutboxNotificacion;
import com.donatrack.servicionotificaciones.domain.OutboxNotificacion.EstadoOutbox;
import com.donatrack.servicionotificaciones.domain.TipoContacto;
import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.repositories.NotificacionRepository;
import com.donatrack.servicionotificaciones.repositories.OutboxNotificacionRepository;
import com.donatrack.servicionotificaciones.service.notificadores.Notificador;
import com.donatrack.servicionotificaciones.service.notificadores.NotificadorImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class NotificadorTest {

  @Test
  @DisplayName("Persiste notificación y encola mensaje en Outbox cuando el usuario tiene medio principal")
  void notificar_ConMedioPrincipal_EncolaEnOutbox() {
    NotificacionRepository notificacionRepo = mock(NotificacionRepository.class);
    OutboxNotificacionRepository outboxRepo = mock(OutboxNotificacionRepository.class);

    when(notificacionRepo.save(any(Notificacion.class))).thenAnswer(inv -> {
      Notificacion n = inv.getArgument(0);
      n.setId(55L);
      return n;
    });

    Notificador notificador = new NotificadorImpl(notificacionRepo, outboxRepo);

    Usuario usuario = new Usuario();
    usuario.setId(17L);
    MedioDeContacto medio = new MedioDeContacto("contacto@escobar.org", TipoContacto.EMAIL);
    medio.setPredeterminado(true);
    usuario.getGestorContactos().agregarMedioDeContacto(medio);

    String mensaje = "Se asignó a tu organización la donación #2.";
    Notificacion resultado = notificador.notificar(
        mensaje,
        usuario,
        "Nueva donación asignada");

    assertNotNull(resultado);
    assertEquals("Nueva donación asignada", resultado.getTitulo());
    assertEquals(55L, resultado.getId());

    verify(notificacionRepo).save(any(Notificacion.class));

    ArgumentCaptor<OutboxNotificacion> outboxCaptor =
        ArgumentCaptor.forClass(OutboxNotificacion.class);
    verify(outboxRepo).save(outboxCaptor.capture());

    OutboxNotificacion outboxGuardado = outboxCaptor.getValue();
    assertEquals(55L, outboxGuardado.getNotificacionId());
    assertEquals(TipoContacto.EMAIL, outboxGuardado.getTipoContacto());
    assertEquals("contacto@escobar.org", outboxGuardado.getDestinatario());
    assertEquals(mensaje, outboxGuardado.getMensaje());
    assertEquals(EstadoOutbox.PENDIENTE, outboxGuardado.getEstado());
  }

  @Test
  @DisplayName("Persiste notificación sin encolar en Outbox cuando el usuario no tiene medio externo")
  void notificar_SinMedioPrincipal_SoloGuardaEnPanel() {
    NotificacionRepository notificacionRepo = mock(NotificacionRepository.class);
    OutboxNotificacionRepository outboxRepo = mock(OutboxNotificacionRepository.class);

    when(notificacionRepo.save(any(Notificacion.class))).thenAnswer(inv -> {
      Notificacion n = inv.getArgument(0);
      n.setId(56L);
      return n;
    });

    Notificador notificador = new NotificadorImpl(notificacionRepo, outboxRepo);

    Usuario usuario = new Usuario();
    usuario.setId(18L);

    Notificacion resultado = notificador.notificar(
        "Aviso interno en plataforma",
        usuario,
        "Aviso general");

    assertNotNull(resultado);
    assertEquals(56L, resultado.getId());
    verify(notificacionRepo).save(any(Notificacion.class));
    verify(outboxRepo, never()).save(any(OutboxNotificacion.class));
  }
}
