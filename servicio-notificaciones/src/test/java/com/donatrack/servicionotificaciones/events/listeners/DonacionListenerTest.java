package com.donatrack.servicionotificaciones.events.listeners;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.service.interfaces.DonanteService;
import com.donatrack.servicionotificaciones.service.interfaces.EntidadBeneficiariaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DonacionListenerTest {

  @Test
  @DisplayName("Notifica a ambos (donante y entidad) y aisla fallos para no reencolar en RabbitMQ")
  void recibirDonacionAsignada_NotificaAmbosYNoRelanzaExcepciones() {
    DonanteService donanteService = mock(DonanteService.class);
    EntidadBeneficiariaService entidadService = mock(EntidadBeneficiariaService.class);
    DonacionListener listener = new DonacionListener(donanteService, entidadService);

    NotificacionAsignacionRequest evento = new NotificacionAsignacionRequest();
    evento.setIdUsuario(4L);
    evento.setEntidadUsuarioId(17L);
    evento.setEntidad("Comedor Escobar Sonrisas");
    evento.setDonacionId(2L);
    evento.setDescripcionDonacion("Sillas de oficina");

    listener.recibirDonacionAsignada(evento);

    verify(donanteService).notificarAsignacion(evento);
    verify(entidadService).crearAsignacion(evento);

    listener.recibirDonacionAsignada(null);

    doThrow(new RuntimeException("Donante sin contacto")).when(donanteService)
        .notificarAsignacion(evento);
    doThrow(new RuntimeException("Entidad inexistente")).when(entidadService)
        .crearAsignacion(evento);
    listener.recibirDonacionAsignada(evento);
  }

  @Test
  @DisplayName("Omite invocaciones cuando faltan IDs en evento de asignación")
  void recibirDonacionAsignada_SinIds_NoFallaNiInvoca() {
    DonanteService donanteService = mock(DonanteService.class);
    EntidadBeneficiariaService entidadService = mock(EntidadBeneficiariaService.class);
    DonacionListener listener = new DonacionListener(donanteService, entidadService);

    listener.recibirDonacionAsignada(new NotificacionAsignacionRequest());

    verifyNoInteractions(donanteService, entidadService);
  }
}
