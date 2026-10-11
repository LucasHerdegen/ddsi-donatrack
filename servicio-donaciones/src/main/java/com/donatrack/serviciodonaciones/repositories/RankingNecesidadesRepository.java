package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.RankingNecesidades;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RankingNecesidadesRepository extends JpaRepository<RankingNecesidades, Long> {
  List<RankingNecesidades> findByDonacionId(Long donacionId);
}