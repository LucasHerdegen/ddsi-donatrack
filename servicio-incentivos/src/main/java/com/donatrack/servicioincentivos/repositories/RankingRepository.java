package com.donatrack.servicioincentivos.repositories;

import com.donatrack.servicioincentivos.domain.ranking.Ranking;
import com.donatrack.servicioincentivos.domain.ranking.RankingItem;
import com.donatrack.servicioincentivos.dto.RankingExistentes;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RankingRepository {
  void guardarRanking(Ranking ranking);
  Optional<Ranking> getRanking(LocalDate fecha);
  void guardarTop3(LocalDate fecha, List<RankingItem> top3);
  Optional<List<RankingItem>> getTop3(LocalDate fecha);
  List<RankingExistentes> getExistentes();
}
