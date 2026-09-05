package com.donatrack.serviciodonaciones.batch;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.AsignadorDonaciones;
import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.RankingNecesidades;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import com.donatrack.serviciodonaciones.repositories.DonacionSegmentadaRepository;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import com.donatrack.serviciodonaciones.repositories.RankingNecesidadesRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.stereotype.Component;


@Component
public class AsignacionDonacionesJob implements BatchJob {

  private final AsignadorDonaciones asignador;
  private final DonacionSegmentadaRepository donacionRepo;
  private final EntidadBeneficiariaRepository entidadRepo;
  private final RankingNecesidadesRepository rankingNecesidadesRepository;
  private final AtomicBoolean ejecutando = new AtomicBoolean(false);

  public AsignacionDonacionesJob(
      AsignadorDonaciones asignador,
      DonacionSegmentadaRepository donacionRepository,
      EntidadBeneficiariaRepository entidadRepo,
      RankingNecesidadesRepository rankingNecesidadesRepository
  ) {
    this.asignador = asignador;
    this.donacionRepo = donacionRepository;
    this.entidadRepo = entidadRepo;
    this.rankingNecesidadesRepository = rankingNecesidadesRepository;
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

      List<DonacionSegmentada> donacionesPendientes = donacionRepo.findByTipoEstado(TipoEstadoDonacion.EN_DEPOSITO);
      List<EntidadBeneficiaria> entidades = entidadRepo.findAll();
      for (DonacionSegmentada donacion : donacionesPendientes) {
        List<RankingNecesidades> rankingsGuardar = asignador.asignar(donacion, entidades);
        if (rankingsGuardar.isEmpty() || rankingsGuardar.getFirst().getRankingNecesidades().isEmpty()) {
          errores++;
        } else {
          for (RankingNecesidades ranking : rankingsGuardar) {
            rankingNecesidadesRepository.save(ranking);
          }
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
