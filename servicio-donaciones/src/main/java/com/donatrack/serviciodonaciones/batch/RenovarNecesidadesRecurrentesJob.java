package com.donatrack.serviciodonaciones.batch;

import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.repositories.NecesidadMaterialRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.stereotype.Component;

@Component
public class RenovarNecesidadesRecurrentesJob implements BatchJob {

  private final NecesidadMaterialRepository necesidadMaterialRepository;
  private final AtomicBoolean ejecutando = new AtomicBoolean(false);

  public RenovarNecesidadesRecurrentesJob(NecesidadMaterialRepository necesidadMaterialRepository) {
    this.necesidadMaterialRepository = necesidadMaterialRepository;
  }

  @Override
  public String getNombre() {
    return "renovar-necesidades-recurrentes";
  }

  @Override
  public BatchJobResult ejecutar() {
    if (!ejecutando.compareAndSet(false, true)) {
      var ahora = LocalDateTime.now();
      return new BatchJobResult(
          getNombre(), ahora, ahora, 0, 0, false,
          "Job omitido, ya hay una ejecucion en curso"
      );
    }

    var inicio = LocalDateTime.now();
    int renovadas = 0;
    int errores = 0;

    try {
      LocalDate hoy = LocalDate.now();
      List<NecesidadMaterial> todas = necesidadMaterialRepository.findAll();
      for (NecesidadMaterial necesidad : todas) {
        try {
          if (necesidad.renovarSiCorresponde(hoy)) {
            necesidadMaterialRepository.save(necesidad);
            renovadas++;
          }
        } catch (Exception ex) {
          errores++;
        }
      }
    } finally {
      ejecutando.set(false);
    }

    var fin = LocalDateTime.now();
    return new BatchJobResult(
        getNombre(), inicio, fin, renovadas, errores,
        errores == 0,
        String.format("Renovacion completada: %d renovadas, %d errores", renovadas, errores)
    );
  }
}
