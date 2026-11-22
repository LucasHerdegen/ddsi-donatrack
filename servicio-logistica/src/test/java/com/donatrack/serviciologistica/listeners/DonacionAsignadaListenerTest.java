package com.donatrack.serviciologistica.listeners;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.donatrack.serviciologistica.dtos.bienes.BienDto;
import com.donatrack.serviciologistica.dtos.donaciones.DonacionAsignadaRequest;
import com.donatrack.serviciologistica.services.EntregasService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DonacionAsignadaListenerTest {

  @Test
  @DisplayName("Consume evento donacion.asignada y delega creacion idempotente de Entrega")
  void recibirDonacionAsignada_DelegaEnEntregasServiceYCachaErrores() {
    EntregasService entregasService = mock(EntregasService.class);
    DonacionAsignadaListener listener = new DonacionAsignadaListener(entregasService);

    BienDto bien = new BienDto("Sillas", "unidades", 10);
    DonacionAsignadaRequest evento = new DonacionAsignadaRequest(
        2L,
        4L,
        List.of(bien),
        "Calle Asborno 840",
        -34.35,
        -58.78,
        15.0,
        0.5,
        1L,
        17L);

    listener.recibirDonacionAsignada(evento);
    verify(entregasService).crearEntregaConDonacion(evento);

    doThrow(new RuntimeException("Mongo error")).when(entregasService)
        .crearEntregaConDonacion(evento);
    listener.recibirDonacionAsignada(evento);
  }

  @Test
  @DisplayName("Ignora evento nulo o sin donacionId")
  void recibirDonacionAsignada_Invalido_NoInvocaServicio() {
    EntregasService entregasService = mock(EntregasService.class);
    DonacionAsignadaListener listener = new DonacionAsignadaListener(entregasService);

    listener.recibirDonacionAsignada(null);
    listener.recibirDonacionAsignada(
        new DonacionAsignadaRequest(null, 4L, List.of(), "dest", 0, 0, 1, 1, 1L, 17L));

    verifyNoInteractions(entregasService);
  }
}
