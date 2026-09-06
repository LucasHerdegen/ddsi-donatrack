package com.donatrack.servicioincentivos.repositories;

import com.donatrack.servicioincentivos.domain.mision.Mision;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MisionJpaRepository extends JpaRepository<Mision, Long> {
}
