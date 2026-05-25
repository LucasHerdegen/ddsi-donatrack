package com.donatrack.serviciodonaciones.batch;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.AsignadorDonaciones;
import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.EstadoSugerencia;
import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.SugerenciaAsignacion;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.repositories.DonacionRepository;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import com.donatrack.serviciodonaciones.repositories.SugerenciaRepository;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.stereotype.Component;


@Component
public class AsignacionDonacionesJob implements BatchJob {

  private final AsignadorDonaciones asignador;
  private final DonacionRepository donacionRepo;
  private final EntidadBeneficiariaRepository entidadRepo;
  private final SugerenciaRepository sugerenciaRepo;
  private final AtomicBoolean ejecutando = new AtomicBoolean(false);

  public AsignacionDonacionesJob(
      AsignadorDonaciones asignador,
      DonacionRepository donacionRepository,
      EntidadBeneficiariaRepository entidadRepo,
      SugerenciaRepository sugerenciaRepo
  ) {
    this.asignador = asignador;
    this.donacionRepo = donacionRepository;
    this.entidadRepo = entidadRepo;
    this.sugerenciaRepo = sugerenciaRepo;
  }

  @Override
  public String getNombre() {
    return "asignacion-donaciones";
  }

  @SuppressWarnings("checkstyle:LineLength")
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
    int procesados = 0;
    int errores = 0;

    try {

      List<DonacionSegmentada> donacionesPendientes = donacionRepo.getDonacionesByEstado("EnDeposito");
      List<EntidadBeneficiaria> entidades = entidadRepo.getAllEntidades();

      for (DonacionSegmentada donacion : donacionesPendientes) {

        List<EntidadBeneficiaria> candidatas = asignador.asignar(donacion, entidades);

        SugerenciaAsignacion sugerencia = new SugerenciaAsignacion(
            donacion,
            LocalDateTime.now(),
            EstadoSugerencia.PENDIENTE
        );

        sugerencia.setEntidadesSugeridas(candidatas);

        if (candidatas.isEmpty())
        {
          errores++;
        }
        else
        {
          sugerenciaRepo.save(sugerencia);
        }

        procesados++;
      }

    } finally {
      ejecutando.set(false);
    }
    var fin = LocalDateTime.now();
    return new BatchJobResult(
        getNombre(), inicio, fin, procesados, errores,
        true,
        String.format("Asignacion completada: %d procesadas, %d errores",
            procesados, errores)
    );
  }

}
