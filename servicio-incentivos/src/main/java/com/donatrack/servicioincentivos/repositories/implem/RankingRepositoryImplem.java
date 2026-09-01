package com.donatrack.servicioincentivos.repositories.implem;

import com.donatrack.servicioincentivos.domain.ranking.Ranking;
import com.donatrack.servicioincentivos.domain.ranking.RankingItem;
import com.donatrack.servicioincentivos.repositories.RankingRepository;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class RankingRepositoryImplem implements RankingRepository {

  private final Map<LocalDate, Ranking> rankings = new HashMap<>();
  private final Map<LocalDate, List<RankingItem>> top3s = new HashMap<>();

  @Override
  public void guardarRanking(Ranking ranking) {
    rankings.put(ranking.getFecha(), ranking);
  }

  @Override
  public Optional<Ranking> getRanking(LocalDate fecha) {
    return Optional.ofNullable(rankings.get(fecha));
  }

  @Override
  public void guardarTop3(LocalDate fecha, List<RankingItem> top3) {
    top3s.put(fecha, List.copyOf(top3));
  }

  @Override
  public Optional<List<RankingItem>> getTop3(LocalDate fecha) {
    return Optional.ofNullable(top3s.get(fecha));
  }
}
