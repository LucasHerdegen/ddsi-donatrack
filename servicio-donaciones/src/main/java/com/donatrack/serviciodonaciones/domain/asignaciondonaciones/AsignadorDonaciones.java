package com.donatrack.serviciodonaciones.domain.asignaciondonaciones;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class AsignadorDonaciones {
  private final List<AlgoritmoAsignacion> algoritmos;
  public AsignadorDonaciones(List<AlgoritmoAsignacion> algoritmos) {
    this.algoritmos = new ArrayList<>(algoritmos);
  }
  public List<RankingNecesidades> asignar(DonacionSegmentada donacion, List<EntidadBeneficiaria> entidades) {
    List<RankingNecesidades> rankingsDeAlgoritmos = new ArrayList<>();
    for (AlgoritmoAsignacion algoritmo : algoritmos) {
      rankingsDeAlgoritmos.add(algoritmo.asignar(donacion, entidades));
    }
    if (rankingsDeAlgoritmos.isEmpty()) return new ArrayList<>();

    List<NecesidadMaterial> coincidencias = new ArrayList<>(rankingsDeAlgoritmos.get(0).getRankingNecesidades());
    for (int i = 1; i < rankingsDeAlgoritmos.size(); i++) {
      coincidencias.retainAll(rankingsDeAlgoritmos.get(i).getRankingNecesidades());
    }

    if (!coincidencias.isEmpty()) {
      RankingNecesidades rankingFinal = new RankingNecesidades();
      rankingFinal.setDonacion(donacion);
      rankingFinal.setRankingNecesidades(coincidencias);
      return List.of(rankingFinal);
    }

    return rankingsDeAlgoritmos;
  }
}
