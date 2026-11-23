package com.donatrack.servicionotificaciones.events.listeners;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.service.interfaces.DonanteService;
import com.donatrack.servicionotificaciones.service.interfaces.EntidadBeneficiariaService;
import com.fasterxml.jackson.databind.ObjectMapper;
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

  @Test
  @DisplayName("Deserializa limpiamente el payload enriquecido de donaciones.topic con aliases")
  void deserializacion_CompatibleConPayloadDonacionAsignadaTopic() throws Exception {
    ObjectMapper mapper = new ObjectMapper();

    String json = """
        {
          "donacionId": 2,
          "donanteId": 4,
          "entidadBeneficiariaId": 1,
          "entidadUsuarioId": 17,
          "entidadNombre": "Comedor Escobar Sonrisas",
          "descripcionDonacion": "Sillas de oficina",
          "destino": "Calle Asborno 840",
          "latitud": -34.35,
          "longitud": -58.78,
          "pesoKg": 15.0,
          "volumenM3": 0.5,
          "codigo": "ENT-002",
          "bienes": []
        }
        """;

    NotificacionAsignacionRequest req = mapper.readValue(json, NotificacionAsignacionRequest.class);
    assertEquals(4L, req.getIdUsuario());
    assertEquals("Comedor Escobar Sonrisas", req.getEntidad());
    assertEquals(17L, req.getEntidadUsuarioId());
    assertEquals(1L, req.getEntidadBeneficiariaId());
    assertEquals(2L, req.getDonacionId());
    assertEquals("Sillas de oficina", req.getDescripcionDonacion());
  }
}
