package com.donatrack.serviciodonaciones.domain.asignaciondonaciones;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class CompatibilidadSemantica implements AlgoritmoAsignacion {

  private static final double A1 = 0.40;
  private static final double A2 = 0.40;
  private static final double A3 = 0.20;

  @Override
  public RankingNecesidades asignar(DonacionSegmentada donacion, List<EntidadBeneficiaria> entidades) {
    Map<NecesidadMaterial, Double> puntajes = new HashMap<>();

    String descripcionDonacion = donacion.getBienes().stream()
        .map(Bien::getDescripcion)
        .collect(Collectors.joining(" "));

    int cantDonada = donacion.cantidad();

    for (EntidadBeneficiaria entidad : entidades) {
      for (NecesidadMaterial necesidad : entidad.getNecesidades()) {
        if (!necesidad.esSatisfecha()
            && necesidad.getSubcategoria().getId().equals(donacion.getSubcategoria().getId())) {

          double x1 = calcularSimilitudTextual(descripcionDonacion, necesidad.getDescripcion());
          double x2 = calcularCoberturaVolumen(cantDonada, necesidad.cantidadRestante());
          double x3 = calcularTipoNecesidad(necesidad.isEsRecurrente());

          double score = (A1 * Math.pow(x1, 2)) + (A2 * x2) + (A3 * x3);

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

  private double calcularSimilitudTextual(String donacionStr, String necesidadStr) {
    if (donacionStr == null || necesidadStr == null) return 0;
    int maxLen = Math.max(donacionStr.length(), necesidadStr.length());
    if (maxLen == 0) return 1.0;
    int distance = distanciaLevenshtein(donacionStr, necesidadStr);
    return 1.0 - ((double) distance / maxLen);
  }

  private double calcularCoberturaVolumen(int cantDonada, int cantRequerida) {
    if (cantRequerida == 0) return 0;
    double ratio = (double) cantDonada / cantRequerida;
    return ratio <= 1.0 ? ratio : (1.0 / ratio);
  }

  private double calcularTipoNecesidad(boolean esRecurrente) {
    return esRecurrente ? 0.5 : 1.0;
  }

  private int distanciaLevenshtein(String s1, String s2) {
    int[][] dp = new int[s1.length() + 1][s2.length() + 1];
    for (int i = 0; i <= s1.length(); i++) {
      for (int j = 0; j <= s2.length(); j++) {
        if (i == 0) dp[i][j] = j;
        else if (j == 0) dp[i][j] = i;
        else {
          dp[i][j] = Math.min(
              dp[i - 1][j - 1] + (s1.charAt(i - 1) == s2.charAt(j - 1) ? 0 : 1),
              Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1)
          );
        }
      }
    }
    return dp[s1.length()][s2.length()];
  }
}
