package com.donatrack.servicioincentivos.schedulers;

import com.donatrack.servicioincentivos.services.RankingService;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Job mensual automático que consolida el ranking de donantes del período calendario anterior.
 */
@Component
public class RankingScheduler {

  private static final Logger log = LoggerFactory.getLogger(RankingScheduler.class);

  private final RankingService rankingService;

  public RankingScheduler(RankingService rankingService) {
    this.rankingService = rankingService;
  }

  @Scheduled(cron = "${donatrack.ranking.cron:0 0 1 1 * *}")
  public void calcularRankingMensual() {
    LocalDate periodoAnterior = LocalDate.now().minusMonths(1);
    int anio = periodoAnterior.getYear();
    int mes = periodoAnterior.getMonthValue();
    try {
      var resultado = rankingService.calcularYGuardarRanking(anio, mes);
      log.info("Ranking mensual {}/{} calculado automáticamente ({} donantes)",
          mes, anio, resultado.donantes().size());
    } catch (Exception ex) {
      log.error("Error al calcular automáticamente el ranking mensual {}/{}: {}",
          mes, anio, ex.getMessage());
    }
  }
}
