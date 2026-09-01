package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.RankingNecesidades;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RankingNecesidadesRepository extends JpaRepository<RankingNecesidades, Long> {
}