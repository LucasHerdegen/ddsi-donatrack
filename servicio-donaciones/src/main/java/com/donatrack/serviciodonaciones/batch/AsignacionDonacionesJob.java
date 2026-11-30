package com.donatrack.serviciodonaciones.batch;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.AsignadorDonaciones;
import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.RankingNecesidades;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import com.donatrack.serviciodonaciones.repositories.DonacionSegmentadaRepository;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import com.donatrack.serviciodonaciones.repositories.RankingNecesidadesRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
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
      RankingNecesidadesRepository rankingNecesidadesRepository) {
    this.asignador = asignador;
    this.donacionRepo = donacionRepository;
    this.entidadRepo = entidadRepo;
    this.rankingNecesidadesRepository = rankingNecesidadesRepository;
  }

  @Override
  public String getNombre() {
    return "asignacion-donaciones";
  }

  public boolean estaEjecutando() {
    return ejecutando.get();
  }

  public boolean intentarReservarEjecucion() {
    return ejecutando.compareAndSet(false, true);
  }

  public void liberarReserva() {
    ejecutando.set(false);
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
    return ejecutarProtegido();
  }

  @Transactional
  public BatchJobResult ejecutarReservado() {
    return ejecutarProtegido();
  }

  private BatchJobResult ejecutarProtegido() {
    LocalDateTime inicio = LocalDateTime.now();
    int procesados = 0;
    int errores = 0;
    int sinCandidatas = 0;

    try {
      List<DonacionSegmentada> donacionesPendientes =
          donacionRepo.findByTipoEstado(TipoEstadoDonacion.EN_DEPOSITO);
      List<EntidadBeneficiaria> entidades = entidadRepo.findAll();
      renovarNecesidadesVencidas(entidades, LocalDate.now());

      for (DonacionSegmentada donacion : donacionesPendientes) {
        try {
          if (donacion.getId() != null) {
            rankingNecesidadesRepository.deleteByDonacionId(donacion.getId());
            rankingNecesidadesRepository.flush();
          }

          List<RankingNecesidades> rankingsGuardar = asignador.asignar(donacion, entidades);
          List<RankingNecesidades> noVacios = rankingsGuardar == null
              ? List.of()
              : rankingsGuardar.stream()
                  .filter(r -> r != null
                      && r.getRankingNecesidades() != null
                      && !r.getRankingNecesidades().isEmpty())
                  .toList();

          if (noVacios.isEmpty()) {
            sinCandidatas++;
          } else {
            for (RankingNecesidades ranking : noVacios) {
              rankingNecesidadesRepository.save(ranking);
            }
          }
          procesados++;
        } catch (Exception ex) {
          errores++;
          procesados++;
          log.error("Error procesando matchmaking para donación {}", donacion.getId(), ex);
        }
      }
    } finally {
      ejecutando.set(false);
    }

    LocalDateTime fin = LocalDateTime.now();
    String resumen = construirResumen(procesados, sinCandidatas, errores);
    return new BatchJobResult(getNombre(), inicio, fin, procesados, errores, true, resumen);
  }

  private String construirResumen(int procesados, int sinCandidatas, int errores) {
    if (procesados == 0) {
      return "Matchmaking completado: no hay donaciones en depósito pendientes de evaluación.";
    }
    String base = String.format(
        "Matchmaking completado: %d %s en depósito %s",
        procesados,
        procesados == 1 ? "donación" : "donaciones",
        procesados == 1 ? "evaluada" : "evaluadas");
    if (sinCandidatas == 0 && errores == 0) {
      return base + ".";
    }
    StringBuilder detalle = new StringBuilder(" (");
    if (sinCandidatas > 0) {
      detalle.append(sinCandidatas).append(" sin necesidades compatibles");
    }
    if (errores > 0) {
      if (sinCandidatas > 0) {
        detalle.append(", ");
      }
      detalle.append(errores).append(errores == 1 ? " error" : " errores");
    }
    detalle.append(").");
    return base + detalle;
  }

  private void renovarNecesidadesVencidas(List<EntidadBeneficiaria> entidades, LocalDate hoy) {
    if (entidades == null) {
      return;
    }
    for (EntidadBeneficiaria entidad : entidades) {
      if (entidad == null || entidad.getNecesidades() == null) {
        continue;
      }
      for (NecesidadMaterial necesidad : entidad.getNecesidades()) {
        if (necesidad != null && necesidad.renovarSiCorresponde(hoy)) {
          log.info(
              "Renovación automática aplicada sobre necesidad recurrente {}",
              necesidad.getId());
        }
      }
    }
  }
}
