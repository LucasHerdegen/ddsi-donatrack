package com.donatrack.serviciodonaciones.batch;

import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.repositories.NecesidadMaterialRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class RenovarNecesidadesRecurrentesJob implements BatchJob {

  private final NecesidadMaterialRepository necesidadMaterialRepository;
  private final AtomicBoolean ejecutando = new AtomicBoolean(false);

  @Override
  public String getNombre() {
    return "renovar-necesidades-recurrentes";
  }

  @Override
  @Transactional
  public BatchJobResult ejecutar() {
    if (!ejecutando.compareAndSet(false, true)) {
      LocalDateTime ahora = LocalDateTime.now();
      return new BatchJobResult(
          getNombre(),
          ahora,
          ahora,
          0,
          0,
          false,
          "Job omitido, ya hay una ejecución en curso");
    }

    LocalDateTime inicio = LocalDateTime.now();
    int evaluadas = 0;
    int renovadas = 0;
    int errores = 0;

    try {
      LocalDate hoy = LocalDate.now();
      List<NecesidadMaterial> recurrentes = necesidadMaterialRepository.findByEsRecurrenteTrue();
      if (recurrentes.isEmpty()) {
        recurrentes = necesidadMaterialRepository.findAll();
      }
      for (NecesidadMaterial necesidad : recurrentes) {
        try {
          if (necesidad.renovarSiCorresponde(hoy)) {
            necesidadMaterialRepository.save(necesidad);
            renovadas++;
          }
          evaluadas++;
        } catch (Exception ex) {
          errores++;
          evaluadas++;
          log.error(
              "Error renovando necesidad recurrente {}",
              necesidad != null ? necesidad.getId() : null,
              ex);
        }
      }
    } finally {
      ejecutando.set(false);
    }

    LocalDateTime fin = LocalDateTime.now();
    return new BatchJobResult(
        getNombre(),
        inicio,
        fin,
        renovadas,
        errores,
        errores == 0,
        String.format(
            "Renovación completada: %d evaluadas, %d renovadas, %d errores",
            evaluadas,
            renovadas,
            errores));
  }
}
