package com.donatrack.servicioincentivos.repositories.implem;

import com.donatrack.servicioincentivos.domain.ranking.Ranking;
import com.donatrack.servicioincentivos.domain.ranking.RankingItem;
import com.donatrack.servicioincentivos.repositories.RankingRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class RankingRepositoryImplem implements RankingRepository {

  private final Map<String, Ranking> rankings = new HashMap<>();
  private final Map<String, List<RankingItem>> top3s = new HashMap<>();

  @Override
  public void guardarRanking(Ranking ranking) {
    rankings.put(clave(ranking.getAnio(), ranking.getMes()), ranking);
  }

  @Override
  public Optional<Ranking> getRanking(int anio, int mes) {
    return Optional.ofNullable(rankings.get(clave(anio, mes)));
  }

  @Override
  public void guardarTop3(int anio, int mes, List<RankingItem> top3) {
    top3s.put(clave(anio, mes), List.copyOf(top3));
  }

  @Override
  public Optional<List<RankingItem>> getTop3(int anio, int mes) {
    return Optional.ofNullable(top3s.get(clave(anio, mes)));
  }

  private String clave(int anio, int mes) {
    return anio + "-" + mes;
  }
}
