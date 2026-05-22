package com.donatrack.servicioincentivos.repositories;

import com.donatrack.servicioincentivos.domain.ranking.Ranking;
import com.donatrack.servicioincentivos.domain.ranking.RankingItem;
import java.util.List;
import java.util.Optional;

public interface RankingRepository {
  void guardarRanking(Ranking ranking);
  Optional<Ranking> getRanking(int anio, int mes);
  void guardarTop3(int anio, int mes, List<RankingItem> top3);
  Optional<List<RankingItem>> getTop3(int anio, int mes);
}
