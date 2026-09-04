package com.donatrack.servicioincentivos.repositories;

import com.donatrack.servicioincentivos.domain.ranking.Ranking;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RankingJpaRepository extends JpaRepository<Ranking, Long> {
  Optional<Ranking> findByFecha(LocalDate fecha);
}
