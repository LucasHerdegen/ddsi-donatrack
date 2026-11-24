package com.donatrack.servicioincentivos.repositories;

import com.donatrack.servicioincentivos.domain.mision.Insignia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

public interface InsigniaJpaRepository extends JpaRepository<Insignia, Long> {

  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  @Query("UPDATE Insignia i SET i.urlPublicacion = :url WHERE i.id = :id")
  void actualizarUrlPublicacion(@Param("id") Long id, @Param("url") String url);
}
