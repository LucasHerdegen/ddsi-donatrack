package com.donatrack.serviciodonaciones.domain.asignaciondonaciones;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class AsignadorDonaciones {

  private final List<AlgoritmoAsignacion> algoritmos;

  public AsignadorDonaciones(List<AlgoritmoAsignacion> algoritmos) {
    this.algoritmos = algoritmos != null ? new ArrayList<>(algoritmos) : new ArrayList<>();
  }

  public List<RankingNecesidades> asignar(
      DonacionSegmentada donacion,
      List<EntidadBeneficiaria> entidades) {
    if (algoritmos.isEmpty()) {
      return List.of();
    }

    List<AlgoritmoAsignacion> ordenados = algoritmos.stream()
        .sorted(Comparator.comparingInt(this::ordenAlgoritmo))
        .toList();

    List<RankingNecesidades> rankingsIndividuales = new ArrayList<>();
    for (AlgoritmoAsignacion algoritmo : ordenados) {
      RankingNecesidades ranking = algoritmo.asignar(donacion, entidades);
      if (ranking != null) {
        if (ranking.getTipoAlgoritmo() == null) {
          ranking.setTipoAlgoritmo(algoritmo.getTipo());
        }
        if (ranking.getFechaCalculo() == null) {
          ranking.setFechaCalculo(LocalDateTime.now());
        }
        rankingsIndividuales.add(ranking);
      }
    }

    List<RankingNecesidades> rankingsConResultados = rankingsIndividuales.stream()
        .filter(r -> !r.getItems().isEmpty())
        .toList();

    if (rankingsConResultados.isEmpty()) {
      return List.of();
    }

    List<RankingNecesidades> resultado = new ArrayList<>();
    if (rankingsConResultados.size() >= 2) {
      RankingNecesidades consenso = construirRankingConsenso(donacion, rankingsConResultados);
      if (consenso != null && !consenso.getItems().isEmpty()) {
        resultado.add(consenso);
      }
    }
    resultado.addAll(rankingsConResultados);
    return resultado;
  }

  private RankingNecesidades construirRankingConsenso(
      DonacionSegmentada donacion,
      List<RankingNecesidades> rankingsConResultados) {
    Set<Object> clavesComunes = null;
    Map<Object, NecesidadMaterial> necesidadPorClave = new HashMap<>();
    Map<Object, List<Double>> puntajesPorClave = new HashMap<>();

    for (RankingNecesidades ranking : rankingsConResultados) {
      Set<Object> clavesActual = new HashSet<>();
      for (RankingNecesidadItem item : ranking.getItems()) {
        NecesidadMaterial necesidad = item.getNecesidad();
        Object clave = claveDe(necesidad);
        if (clave == null) {
          continue;
        }
        clavesActual.add(clave);
        necesidadPorClave.putIfAbsent(clave, necesidad);
        puntajesPorClave.computeIfAbsent(clave, k -> new ArrayList<>()).add(item.getPuntaje());
      }
      if (clavesComunes == null) {
        clavesComunes = new HashSet<>(clavesActual);
      } else {
        clavesComunes.retainAll(clavesActual);
      }
    }

    if (clavesComunes == null || clavesComunes.isEmpty()) {
      return null;
    }

    for (RankingNecesidades ranking : rankingsConResultados) {
      for (RankingNecesidadItem item : ranking.getItems()) {
        Object clave = claveDe(item.getNecesidad());
        if (clave != null && clavesComunes.contains(clave)) {
          item.setEnConsenso(true);
        }
      }
    }

    List<CandidataConsenso> candidatas = new ArrayList<>();
    for (Object clave : clavesComunes) {
      NecesidadMaterial necesidad = necesidadPorClave.get(clave);
      List<Double> puntajes = puntajesPorClave.getOrDefault(clave, List.of());
      double promedio = puntajes.stream()
          .mapToDouble(Double::doubleValue)
          .average()
          .orElse(0.0);
      double redondeado = Math.round(promedio * 10000.0) / 10000.0;
      candidatas.add(new CandidataConsenso(necesidad, redondeado));
    }

    candidatas.sort(Comparator
        .comparingDouble(CandidataConsenso::promedio)
        .reversed()
        .thenComparing(
            c -> c.necesidad().getId(),
            Comparator.nullsLast(Comparator.naturalOrder())));

    RankingNecesidades consenso = new RankingNecesidades();
    consenso.setDonacion(donacion);
    consenso.setTipoAlgoritmo(TipoAlgoritmoAsignacion.COINCIDENCIAS);
    consenso.setFechaCalculo(LocalDateTime.now());

    int limite = Math.min(10, candidatas.size());
    for (int i = 0; i < limite; i++) {
      CandidataConsenso candidata = candidatas.get(i);
      String detalle = String.format(
          Locale.ROOT,
          "En Top 10 de ambos algoritmos · Promedio %.2f",
          candidata.promedio());
      consenso.agregarItem(
          candidata.necesidad(),
          i + 1,
          candidata.promedio(),
          detalle,
          true);
    }
    return consenso;
  }

  private Object claveDe(NecesidadMaterial necesidad) {
    if (necesidad == null) {
      return null;
    }
    return necesidad.getId() != null ? necesidad.getId() : necesidad;
  }

  private int ordenAlgoritmo(AlgoritmoAsignacion algoritmo) {
    if (algoritmo == null || algoritmo.getTipo() == null) {
      return 99;
    }
    return switch (algoritmo.getTipo()) {
      case COMPATIBILIDAD_SEMANTICA -> 1;
      case PRIORIDAD_SUBATENDIDOS -> 2;
      case COINCIDENCIAS -> 0;
      default -> 50;
    };
  }

  private record CandidataConsenso(NecesidadMaterial necesidad, double promedio) {
  }
}
