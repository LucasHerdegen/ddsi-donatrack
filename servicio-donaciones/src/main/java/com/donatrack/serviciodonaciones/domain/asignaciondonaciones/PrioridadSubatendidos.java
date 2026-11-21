package com.donatrack.serviciodonaciones.domain.asignaciondonaciones;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.repositories.DonacionSegmentadaRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class PrioridadSubatendidos implements AlgoritmoAsignacion {

  private static final double ALPHA = 0.1;
  private final DonacionSegmentadaRepository donacionRepository;

  public PrioridadSubatendidos(DonacionSegmentadaRepository donacionRepository) {
    this.donacionRepository = donacionRepository;
  }

  @Override
  public RankingNecesidades asignar(DonacionSegmentada donacion, List<EntidadBeneficiaria> entidades) {
    Map<NecesidadMaterial, Double> puntajes = new HashMap<>();
    LocalDate hace3Meses = LocalDate.now().minusMonths(3);

    for (EntidadBeneficiaria entidad : entidades) {

      int cantDonacionesTrimestre = donacionRepository.contarDonacionesUltimoTrimestre(entidad.getId(), hace3Meses);
      double score = 1.0 / (1.0 + (ALPHA * cantDonacionesTrimestre));

      for (NecesidadMaterial necesidad : entidad.getNecesidades()) {
        if (!necesidad.esSatisfecha()
            && necesidad.getSubcategoria().getId().equals(donacion.getSubcategoria().getId())) {

          puntajes.put(necesidad, score);
        }
      }
    }

    List<NecesidadMaterial> top10 = puntajes.entrySet().stream()
        .sorted(Map.Entry.<NecesidadMaterial, Double>comparingByValue().reversed())
        .limit(10)
        .map(Map.Entry::getKey)
        .collect(Collectors.toList());

    RankingNecesidades ranking = new RankingNecesidades();
    ranking.setDonacion(donacion);
    ranking.setRankingNecesidades(top10);
    return ranking;
  }
}