package com.donatrack.serviciologistica.batch;

import com.donatrack.serviciologistica.batch.logging.BatchJobLogger;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BatchScheduler {

  private final AsignacionRutasJob asignacionJob;
  private final BatchJobLogger logger;

  public BatchScheduler(
      AsignacionRutasJob asignacionJob,
      BatchJobLogger logger
  ) {
    this.asignacionJob = asignacionJob;
    this.logger = logger;
  }

  @Scheduled(cron = "0 0 3 * * *")
  public void ejecutarAsignacionRutas() {
    ejecutarJob(asignacionJob);
  }

  private void ejecutarJob(BatchJob job) {
    try {
      BatchJobResult resultado = job.ejecutar();
      if (resultado != null) {
        logger.finJob(resultado);
      }
    } catch (Exception e) {
      logger.errorJob(job.getNombre(), e);
    }
  }
}
