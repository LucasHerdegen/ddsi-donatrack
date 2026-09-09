package com.donatrack.servicioincentivos.repositories;

import com.donatrack.servicioincentivos.domain.mision.Mision;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MisionJpaRepository extends JpaRepository<Mision, Long> {

}
