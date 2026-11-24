package com.donatrack.serviciodonaciones.domain.asignaciondonaciones;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import com.donatrack.serviciodonaciones.repositories.DonacionSegmentadaRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PrioridadSubatendidos implements AlgoritmoAsignacion {

  private static final List<TipoEstadoDonacion> ESTADOS_EXCLUIDOS =
      List.of(TipoEstadoDonacion.VENCIDA, TipoEstadoDonacion.ENTREGA_FALLIDA);

  private final DonacionSegmentadaRepository donacionRepository;
  private final double alpha;

  public PrioridadSubatendidos(DonacionSegmentadaRepository donacionRepository) {
    this(donacionRepository, 0.10);
  }

  @Autowired
  public PrioridadSubatendidos(
      DonacionSegmentadaRepository donacionRepository,
      @Value("${matchmaking.subatendidos.alpha:0.10}") double alpha) {
    this.donacionRepository = donacionRepository;
    this.alpha = alpha;
  }

  @Override
  public TipoAlgoritmoAsignacion getTipo() {
    return TipoAlgoritmoAsignacion.PRIORIDAD_SUBATENDIDOS;
  }

  @Override
  public RankingNecesidades asignar(
      DonacionSegmentada donacion,
      List<EntidadBeneficiaria> entidades) {
    RankingNecesidades ranking = new RankingNecesidades();
    ranking.setDonacion(donacion);
    ranking.setTipoAlgoritmo(getTipo());
    ranking.setFechaCalculo(LocalDateTime.now());

    if (donacion == null || donacion.getSubcategoria() == null
        || donacion.getSubcategoria().getId() == null || entidades == null) {
      return ranking;
    }

    LocalDate hoy = LocalDate.now();
    LocalDate hace3Meses = hoy.minusMonths(3);
    Long subcategoriaDonacionId = donacion.getSubcategoria().getId();
    Map<Long, Integer> enCaminoPorNecesidad =
        FiltroCandidatasMatchmaking.precalcularCompromisosEnCamino(
            donacionRepository, entidades, subcategoriaDonacionId, hoy);
    List<CandidataSubatendida> candidatas = new ArrayList<>();

    for (EntidadBeneficiaria entidad : entidades) {
      if (entidad == null || entidad.getNecesidades() == null) {
        continue;
      }

      int cantDonacionesTrimestre = donacionRepository
          .contarDonacionesUltimoTrimestreExcluyendoEstados(
              entidad.getId(),
              hace3Meses,
              ESTADOS_EXCLUIDOS);
      double score = 1.0 / (1.0 + (alpha * cantDonacionesTrimestre));
      String detalle = "Donaciones último trimestre: " + cantDonacionesTrimestre;

      for (NecesidadMaterial necesidad : entidad.getNecesidades()) {
        int cantObjetivo = FiltroCandidatasMatchmaking.calcularCantidadObjetivoDisponible(
            necesidad, subcategoriaDonacionId, hoy, enCaminoPorNecesidad);
        if (cantObjetivo <= 0) {
          continue;
        }
        candidatas.add(new CandidataSubatendida(necesidad, score, detalle));
      }
    }

    candidatas.sort(Comparator
        .comparingDouble(CandidataSubatendida::score)
        .reversed()
        .thenComparing(c -> c.necesidad().isEsUrgente(), Comparator.reverseOrder())
        .thenComparing(
            c -> c.necesidad().getId(),
            Comparator.nullsLast(Comparator.naturalOrder())));

    int limite = Math.min(10, candidatas.size());
    for (int i = 0; i < limite; i++) {
      CandidataSubatendida candidata = candidatas.get(i);
      ranking.agregarItem(
          candidata.necesidad(),
          i + 1,
          redondearScore(candidata.score()),
          candidata.detalle(),
          false);
    }
    return ranking;
  }

  private double redondearScore(double valor) {
    return Math.round(valor * 10000.0) / 10000.0;
  }

  private record CandidataSubatendida(
      NecesidadMaterial necesidad,
      double score,
      String detalle) {
  }
}
