package com.donatrack.servicionotificaciones.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.servicionotificaciones.domain.MedioDeContacto;
import com.donatrack.servicionotificaciones.domain.Notificacion;
import com.donatrack.servicionotificaciones.domain.TipoContacto;
import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.repositories.NotificacionRepository;
import com.donatrack.servicionotificaciones.service.notificadores.NotificacionEstrategias;
import com.donatrack.servicionotificaciones.service.notificadores.Notificador;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NotificadorTest {

  @Test
  @DisplayName("Persiste la notificación aunque falle el envío externo (SendGrid/Twilio)")
  void notificar_FalloEnCanalExterno_NoReviertePersistenciaEnBd() {
    NotificacionEstrategias emailStrategy = mock(NotificacionEstrategias.class);
    when(emailStrategy.obtenerRegistro()).thenReturn(TipoContacto.EMAIL);
    doThrow(new RuntimeException("Credenciales sandbox inválidas"))
        .when(emailStrategy)
        .enviar(anyString(), anyString(), anyLong());

    NotificacionRepository repo = mock(NotificacionRepository.class);
    when(repo.save(any(Notificacion.class))).thenAnswer(inv -> {
      Notificacion n = inv.getArgument(0);
      n.setId(55L);
      return n;
    });

    Notificador notificador = new Notificador(List.of(emailStrategy), repo);

    Usuario usuario = new Usuario();
    usuario.setId(17L);
    MedioDeContacto medio = new MedioDeContacto("contacto@escobar.org", TipoContacto.EMAIL);
    medio.setPredeterminado(true);
    usuario.getGestorContactos().agregarMedioDeContacto(medio);

    Notificacion resultado = notificador.notificar(
        "Se asignó a tu organización la donación #2.",
        usuario,
        "Nueva donación asignada");

    assertEquals("Nueva donación asignada", resultado.getTitulo());
    verify(repo).save(any(Notificacion.class));
    verify(emailStrategy).enviar(
        "contacto@escobar.org",
        "Se asignó a tu organización la donación #2.",
        55L);
  }
}
