package com.donatrack.serviciodonaciones.batch;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.AsignadorDonaciones;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class AsignacionDonacionesJob implements BatchJob{

  private final AsignadorDonaciones asignador;

  private final AtomicBoolean ejecutando = new AtomicBoolean(false);

  public AsignacionDonacionesJob(AsignadorDonaciones asignador) {
    this.asignador = asignador;
  }

  @Override
  public String getNombre() {
    return "asignacion-donaciones";
  }

  @Override
  public BatchJobResult ejecutar() {
    if(!ejecutando.compareAndSet(false, true)) {
      var ahora = LocalDateTime.now();
      return new BatchJobResult(
          getNombre(), ahora, ahora, 0, 0, true,
          "Job omitido, ya hay una ejecucion en curso"
      );
    }
    var inicio = LocalDateTime.now();
    int procesados = 0;
    int errores = 0;

    try {
      //TODO Falta mayor implementacion del TP, osea faltan los repos
    } finally {
      ejecutando.set(false);
    }
    var fin = LocalDateTime.now();
    return new BatchJobResult(
        getNombre(), inicio, fin, procesados, errores,
        errores == 0,
        String.format("Asignacion completada: %d procesadas, %d errores",
            procesados, errores)
    );
  }

}
