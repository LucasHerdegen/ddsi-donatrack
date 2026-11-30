package com.donatrack.serviciodonaciones.batch.logging;

import com.donatrack.serviciodonaciones.batch.BatchJobResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class BatchJobLogger {
  private static final Logger log = LoggerFactory.getLogger("BATCH");

  public void inicioJob(String nombreJob) {
    log.info("[BATCH] Job {}", nombreJob);
  }

  public void finJob(BatchJobResult resultado) {
    log.info("[BATCH Job '{}' finalizado en {}ms | Procesados: {} | Errores: {} | Exitoso: {}",
          resultado.nombreJob(),
          resultado.duracion().toMillis(),
          resultado.elementosProcesados(),
          resultado.errores(),
          resultado.exitoso()
    );
  }

  public void errorJob(String nombreJob, Exception e) {
    log.error("[BATCH Error en job '{}': {}", nombreJob, e.getMessage(), e);
  }
}
