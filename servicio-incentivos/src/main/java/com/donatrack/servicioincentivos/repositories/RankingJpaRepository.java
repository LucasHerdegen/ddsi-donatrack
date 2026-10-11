package com.donatrack.servicioincentivos.repositories;

import com.donatrack.servicioincentivos.domain.ranking.Ranking;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RankingJpaRepository extends JpaRepository<Ranking, Long> {
  Optional<Ranking> findByFecha(LocalDate fecha);

  @Query("SELECT DISTINCT r.fecha FROM Ranking r ORDER BY r.fecha DESC")
  List<LocalDate> findDistinctFechas();
}
