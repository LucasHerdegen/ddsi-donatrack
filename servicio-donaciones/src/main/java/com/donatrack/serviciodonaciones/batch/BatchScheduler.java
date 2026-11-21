package com.donatrack.serviciodonaciones.batch;

import com.donatrack.serviciodonaciones.batch.logging.BatchJobLogger;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BatchScheduler {
  private final AsignacionDonacionesJob asignacionJob;
  private final RenovarNecesidadesRecurrentesJob renovarNecesidadesJob;
  private final BatchJobLogger logger;

  public BatchScheduler(
      AsignacionDonacionesJob asignacionJob,
      RenovarNecesidadesRecurrentesJob renovarNecesidadesJob,
      BatchJobLogger logger
  ) {
    this.asignacionJob = asignacionJob;
    this.renovarNecesidadesJob = renovarNecesidadesJob;
    this.logger = logger;
  }

  @Scheduled(cron = "0 0 1 * * *")
  public void ejecutarRenovacionNecesidades() {
    ejecutarJob(renovarNecesidadesJob);
  }

  @Scheduled(cron = "0 0 2 * * *")
  public void ejecutarAsignacionDonaciones() {
    ejecutarJob(asignacionJob);
  }

  private void ejecutarJob(BatchJob job) {
    try{
      BatchJobResult resultado = job.ejecutar();
      logger.finJob(resultado);
    } catch (Exception e) {
      logger.errorJob(job.getNombre(), e);
    }
  }

}
