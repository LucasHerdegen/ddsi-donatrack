package com.donatrack.serviciodonaciones.batch;

import com.donatrack.serviciodonaciones.batch.logging.BatchJobLogger;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AsignacionAsyncDispatcher {

  private final AsignacionDonacionesJob asignacionJob;
  private final BatchJobLogger batchJobLogger;

  @Async
  public void ejecutarReservadoAsync() {
    batchJobLogger.inicioJob(asignacionJob.getNombre());
    try {
      BatchJobResult resultado = asignacionJob.ejecutarReservado();
      batchJobLogger.finJob(resultado);
    } catch (Exception e) {
      batchJobLogger.errorJob(asignacionJob.getNombre(), e);
    }
  }
}
