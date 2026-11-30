package com.donatrack.servicioincentivos.repositories.implem;

import com.donatrack.servicioincentivos.domain.ranking.Ranking;
import com.donatrack.servicioincentivos.domain.ranking.RankingItem;
import com.donatrack.servicioincentivos.dto.RankingExistentes;
import com.donatrack.servicioincentivos.exceptions.RankingNotFoundException;
import com.donatrack.servicioincentivos.repositories.RankingJpaRepository;
import com.donatrack.servicioincentivos.repositories.RankingRepository;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
public class RankingRepositoryImplem implements RankingRepository {

  private final RankingJpaRepository rankingJpaRepository;

  @Override
  @Transactional
  public void guardarRanking(Ranking ranking) {
    rankingJpaRepository.findByFecha(ranking.getFecha())
        .ifPresentOrElse(
            existente -> existente.reemplazarItems(ranking.getItems()),
            () -> rankingJpaRepository.save(ranking));
  }

  @Override
  public Optional<Ranking> getRanking(LocalDate fecha) {
    return rankingJpaRepository.findByFecha(fecha);
  }

  @Override
  @Transactional
  public void guardarTop3(LocalDate fecha, List<RankingItem> top3) {
    Ranking ranking = rankingJpaRepository.findByFecha(fecha)
        .orElseThrow(() -> new RankingNotFoundException(fecha.getYear(), fecha.getMonthValue()));

    Set<Long> donantesTop3 = top3.stream().map(RankingItem::getDonanteId).collect(Collectors.toSet());
    ranking.getItems().forEach(item -> item.setEsTop3(donantesTop3.contains(item.getDonanteId())));
  }

  @Override
  public Optional<List<RankingItem>> getTop3(LocalDate fecha) {
    return rankingJpaRepository.findByFecha(fecha)
        .map(ranking -> ranking.getItems().stream()
            .filter(RankingItem::isEsTop3)
            .sorted(Comparator.comparingInt(RankingItem::getPosicion))
            .toList())
        .filter(items -> !items.isEmpty());
  }

  @Override
  public List<RankingExistentes> getExistentes() {
    return rankingJpaRepository.findDistinctFechas().stream()
        .map(fecha -> new RankingExistentes(fecha.getYear(), fecha.getMonthValue()))
        .distinct()
        .toList();
  }
}
