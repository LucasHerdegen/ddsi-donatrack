package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.RankingNecesidades;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RankingNecesidadesRepository extends JpaRepository<RankingNecesidades, Long> {

  List<RankingNecesidades> findByDonacionId(Long donacionId);

  List<RankingNecesidades> findByDonacionIdOrderByIdAsc(Long donacionId);

  void deleteByDonacionId(Long donacionId);
}
