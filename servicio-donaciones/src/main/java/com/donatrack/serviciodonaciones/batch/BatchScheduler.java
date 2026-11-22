package com.donatrack.serviciodonaciones.batch;

import com.donatrack.serviciodonaciones.batch.logging.BatchJobLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BatchScheduler {

  private final AsignacionDonacionesJob asignacionJob;
  private final RenovarNecesidadesRecurrentesJob renovarNecesidadesJob;
  private final BatchJobLogger logger;

  public BatchScheduler(AsignacionDonacionesJob asignacionJob, BatchJobLogger logger) {
    this(asignacionJob, null, logger);
  }

  @Autowired
  public BatchScheduler(
      AsignacionDonacionesJob asignacionJob,
      RenovarNecesidadesRecurrentesJob renovarNecesidadesJob,
      BatchJobLogger logger) {
    this.asignacionJob = asignacionJob;
    this.renovarNecesidadesJob = renovarNecesidadesJob;
    this.logger = logger;
  }

  @Scheduled(cron = "${app.scheduling.renovacion-necesidades-cron:0 5 0 * * *}")
  public void ejecutarRenovacionNecesidades() {
    if (renovarNecesidadesJob != null) {
      ejecutarJob(renovarNecesidadesJob);
    }
  }

  @Scheduled(cron = "${app.scheduling.asignacion-cron:0 0 2 * * *}")
  public void ejecutarAsignacionDonaciones() {
    ejecutarJob(asignacionJob);
  }

  private void ejecutarJob(BatchJob job) {
    try {
      BatchJobResult resultado = job.ejecutar();
      logger.finJob(resultado);
    } catch (Exception e) {
      logger.errorJob(job.getNombre(), e);
    }
  }
}
