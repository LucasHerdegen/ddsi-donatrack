package com.donatrack.servicioincentivos.repositories;

import com.donatrack.servicioincentivos.domain.mision.Mision;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MisionJpaRepository extends JpaRepository<Mision, Long> {

  @Query("SELECT m FROM Mision m WHERE m.categoriaDonante.idCat = :idCategoria "
      + "AND m.id NOT IN (SELECT s.sigMisionId FROM Mision s WHERE s.sigMisionId IS NOT NULL) "
      + "ORDER BY m.id")
  List<Mision> findPrimerasDeCategoria(@Param("idCategoria") long idCategoria);
}
