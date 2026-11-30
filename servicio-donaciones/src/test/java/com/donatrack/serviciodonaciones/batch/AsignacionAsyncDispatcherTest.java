package com.donatrack.serviciodonaciones.batch;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.serviciodonaciones.batch.logging.BatchJobLogger;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AsignacionAsyncDispatcherTest {

  @Mock
  private AsignacionDonacionesJob asignacionJob;

  @Mock
  private BatchJobLogger batchJobLogger;

  @InjectMocks
  private AsignacionAsyncDispatcher dispatcher;

  @Test
  @DisplayName("Happy Path: ejecutarReservadoAsync ejecuta el job reservado y registra inicio/fin")
  void ejecutarReservadoAsync_EjecutaJobYRegistraLog() {
    BatchJobResult resultado = new BatchJobResult(
        "asignacion-donaciones",
        LocalDateTime.now(),
        LocalDateTime.now(),
        3,
        0,
        true,
        "Matchmaking completado: 3 donaciones en depósito evaluadas.");
    when(asignacionJob.getNombre()).thenReturn("asignacion-donaciones");
    when(asignacionJob.ejecutarReservado()).thenReturn(resultado);

    dispatcher.ejecutarReservadoAsync();

    verify(batchJobLogger).inicioJob("asignacion-donaciones");
    verify(asignacionJob).ejecutarReservado();
    verify(batchJobLogger).finJob(resultado);
    verify(batchJobLogger, never()).errorJob(any(), any());
  }

  @Test
  @DisplayName("Failing Path: ejecutarReservadoAsync captura excepción y registra error")
  void ejecutarReservadoAsync_CuandoFallaJob_RegistraError() {
    RuntimeException fallo = new RuntimeException("Error de base de datos");
    when(asignacionJob.getNombre()).thenReturn("asignacion-donaciones");
    when(asignacionJob.ejecutarReservado()).thenThrow(fallo);

    dispatcher.ejecutarReservadoAsync();

    verify(batchJobLogger).inicioJob("asignacion-donaciones");
    verify(asignacionJob).ejecutarReservado();
    verify(batchJobLogger).errorJob("asignacion-donaciones", fallo);
    verify(batchJobLogger, never()).finJob(any());
  }
}
