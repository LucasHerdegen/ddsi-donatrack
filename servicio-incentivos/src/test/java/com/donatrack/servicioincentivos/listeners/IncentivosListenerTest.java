package com.donatrack.servicioincentivos.listeners;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.donatrack.servicioincentivos.dto.DonanteActualizadoEvento;
import com.donatrack.servicioincentivos.dto.UsuarioRegistradoEvento;
import com.donatrack.servicioincentivos.services.DonacionService;
import com.donatrack.servicioincentivos.services.DonanteService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

class IncentivosListenerTest {

  @Test
  @DisplayName("onDonanteActualizado reintenta actualización ante colisión concurrente de PK")
  void onDonanteActualizado_ColisionPk_ReintentaActualizacion() {
    DonacionService donacionService = mock(DonacionService.class);
    DonanteService donanteService = mock(DonanteService.class);

    doThrow(new DataIntegrityViolationException("Duplicate entry"))
        .doNothing()
        .when(donanteService).actualizarNombreDonante(34L, "Ana Navarro");

    IncentivosListener listener = new IncentivosListener(donacionService, donanteService);
    listener.onDonanteActualizado(new DonanteActualizadoEvento(34L, "Ana Navarro"));

    verify(donanteService, times(2)).actualizarNombreDonante(34L, "Ana Navarro");
  }

  @Test
  @DisplayName("onUsuarioRegistrado ignora de forma idempotente colisión concurrente de PK")
  void onUsuarioRegistrado_ColisionPk_NoPropagaExcepcion() {
    DonacionService donacionService = mock(DonacionService.class);
    DonanteService donanteService = mock(DonanteService.class);
    UsuarioRegistradoEvento evento = new UsuarioRegistradoEvento(34L, "ana@mail.com", "DONANTE");

    doThrow(new DataIntegrityViolationException("Duplicate entry"))
        .when(donanteService).registrarDonante(evento);

    IncentivosListener listener = new IncentivosListener(donacionService, donanteService);
    listener.onUsuarioRegistrado(evento);

    verify(donanteService, times(1)).registrarDonante(evento);
  }
}
