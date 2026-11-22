package com.donatrack.servicioincentivos.repositories;

import com.donatrack.servicioincentivos.domain.donante.Donante;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DonanteJpaRepository extends JpaRepository<Donante, Long> {

  @Query("SELECT d FROM Donante d JOIN d.historialDonaciones h WHERE h.id = :donacionId")
  Optional<Donante> findByDonacionId(@Param("donacionId") Long donacionId);

  @Query(
      "SELECT COUNT(d.id) FROM Donante d "
          + "WHERE (SELECT COUNT(i) FROM d.insigniasObtenidas i "
          + "WHERE YEAR(i.fecha) = :anio AND MONTH(i.fecha) = :mes) > :misiones")
  long contarDonantesConMasMisionesEnMes(
      @Param("anio") int anio,
      @Param("mes") int mes,
      @Param("misiones") long misiones);
}
