package com.donatrack.serviciodonaciones.domain.asignaciondonaciones;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.repositories.DonacionSegmentadaRepository;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CompatibilidadSemantica implements AlgoritmoAsignacion {

  private final DonacionSegmentadaRepository donacionRepository;
  private final double pesoTextual;
  private final double pesoVolumen;
  private final double pesoTipo;

  public CompatibilidadSemantica() {
    this(null, 0.40, 0.40, 0.20);
  }

  public CompatibilidadSemantica(double pesoTextual, double pesoVolumen, double pesoTipo) {
    this(null, pesoTextual, pesoVolumen, pesoTipo);
  }

  @Autowired
  public CompatibilidadSemantica(
      @Autowired(required = false) DonacionSegmentadaRepository donacionRepository,
      @Value("${matchmaking.semantica.a1:0.40}") double pesoTextual,
      @Value("${matchmaking.semantica.a2:0.40}") double pesoVolumen,
      @Value("${matchmaking.semantica.a3:0.20}") double pesoTipo) {
    this.donacionRepository = donacionRepository;
    this.pesoTextual = pesoTextual;
    this.pesoVolumen = pesoVolumen;
    this.pesoTipo = pesoTipo;
  }

  @Override
  public TipoAlgoritmoAsignacion getTipo() {
    return TipoAlgoritmoAsignacion.COMPATIBILIDAD_SEMANTICA;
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

    String descripcionDonacion = extraerDescripcionDonacion(donacion);
    int cantDonada = donacion.cantidad();
    Long subcategoriaDonacionId = donacion.getSubcategoria().getId();
    LocalDate hoy = LocalDate.now();
    Map<Long, Integer> enCaminoPorNecesidad =
        FiltroCandidatasMatchmaking.precalcularCompromisosEnCamino(
            donacionRepository, entidades, subcategoriaDonacionId, hoy);
    List<CandidataSemantica> candidatas = new ArrayList<>();

    for (EntidadBeneficiaria entidad : entidades) {
      if (entidad == null || entidad.getNecesidades() == null) {
        continue;
      }
      for (NecesidadMaterial necesidad : entidad.getNecesidades()) {
        int cantObjetivo = FiltroCandidatasMatchmaking.calcularCantidadObjetivoDisponible(
            necesidad, subcategoriaDonacionId, hoy, enCaminoPorNecesidad);
        if (cantObjetivo <= 0) {
          continue;
        }
        double x1 = calcularSimilitudTextual(descripcionDonacion, necesidad.getDescripcion());
        double x2 = calcularCoberturaVolumen(cantDonada, cantObjetivo);
        double x3 = calcularTipoNecesidad(necesidad.isEsRecurrente());
        double score = (pesoTextual * Math.pow(x1, 2)) + (pesoVolumen * x2) + (pesoTipo * x3);
        String detalle = String.format(
            Locale.ROOT,
            "Similitud %.0f%% · Ajuste volumen %.0f%% · %s",
            x1 * 100.0,
            x2 * 100.0,
            necesidad.isEsRecurrente() ? "Recurrente" : "Extraordinaria");
        candidatas.add(new CandidataSemantica(necesidad, score, detalle));
      }
    }

    candidatas.sort(Comparator
        .comparingDouble(CandidataSemantica::score)
        .reversed()
        .thenComparing(
            c -> c.necesidad().getId(),
            Comparator.nullsLast(Comparator.naturalOrder())));

    int limite = Math.min(10, candidatas.size());
    for (int i = 0; i < limite; i++) {
      CandidataSemantica candidata = candidatas.get(i);
      ranking.agregarItem(
          candidata.necesidad(),
          i + 1,
          redondearScore(candidata.score()),
          candidata.detalle(),
          false);
    }
    return ranking;
  }

  private String extraerDescripcionDonacion(DonacionSegmentada donacion) {
    if (donacion.getBienes() == null) {
      return "";
    }
    return donacion.getBienes().stream()
        .filter(Objects::nonNull)
        .map(Bien::getDescripcion)
        .filter(Objects::nonNull)
        .collect(Collectors.joining(" "));
  }

  private double calcularSimilitudTextual(String donacionStr, String necesidadStr) {
    String s1 = normalizarTexto(donacionStr);
    String s2 = normalizarTexto(necesidadStr);
    if (s1.isEmpty() || s2.isEmpty()) {
      return 0.0;
    }
    int maxLen = Math.max(s1.length(), s2.length());
    int distance = distanciaLevenshtein(s1, s2);
    return 1.0 - ((double) distance / maxLen);
  }

  private String normalizarTexto(String texto) {
    if (texto == null) {
      return "";
    }
    String trimmed = texto.trim().toLowerCase(Locale.ROOT);
    return Normalizer.normalize(trimmed, Normalizer.Form.NFD)
        .replaceAll("\\p{M}", "");
  }

  private double calcularCoberturaVolumen(int cantDonada, int cantRequerida) {
    if (cantRequerida <= 0 || cantDonada <= 0) {
      return 0.0;
    }
    double ratio = (double) cantDonada / cantRequerida;
    return ratio <= 1.0 ? ratio : (1.0 / ratio);
  }

  private double calcularTipoNecesidad(boolean esRecurrente) {
    return esRecurrente ? 0.5 : 1.0;
  }

  private double redondearScore(double valor) {
    return Math.round(valor * 10000.0) / 10000.0;
  }

  private int distanciaLevenshtein(String s1, String s2) {
    int[][] dp = new int[s1.length() + 1][s2.length() + 1];
    for (int i = 0; i <= s1.length(); i++) {
      for (int j = 0; j <= s2.length(); j++) {
        if (i == 0) {
          dp[i][j] = j;
        } else if (j == 0) {
          dp[i][j] = i;
        } else {
          int costo = s1.charAt(i - 1) == s2.charAt(j - 1) ? 0 : 1;
          dp[i][j] = Math.min(
              dp[i - 1][j - 1] + costo,
              Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1));
        }
      }
    }
    return dp[s1.length()][s2.length()];
  }

  private record CandidataSemantica(
      NecesidadMaterial necesidad,
      double score,
      String detalle) {
  }
}
