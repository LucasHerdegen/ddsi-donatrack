package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DonanteRepository extends JpaRepository<Donante, Long>
{
  @Query(value = "SELECT d FROM Donante d " +
      "WHERE (:#{#query.nombre} IS NULL OR :#{#query.nombre} = '' OR LOWER(d.nombre) LIKE LOWER(CONCAT('%', :#{#query.nombre}, '%'))) " +
      "AND (:#{#query.apellido} IS NULL OR :#{#query.apellido} = '' OR LOWER(d.apellido) LIKE LOWER(CONCAT('%', :#{#query.apellido}, '%'))) " +
      "AND (:#{#query.tipoDonante} IS NULL OR d.tipoDonante = :#{#query.tipoDonante})",
      countQuery = "SELECT count(d) FROM Donante d " +
          "WHERE (:#{#query.nombre} IS NULL OR :#{#query.nombre} = '' OR LOWER(d.nombre) LIKE LOWER(CONCAT('%', :#{#query.nombre}, '%'))) " +
          "AND (:#{#query.apellido} IS NULL OR :#{#query.apellido} = '' OR LOWER(d.apellido) LIKE LOWER(CONCAT('%', :#{#query.apellido}, '%'))) " +
          "AND (:#{#query.tipoDonante} IS NULL OR d.tipoDonante = :#{#query.tipoDonante})")
  Page<Donante> findConFiltros(@Param("query") DonanteQuery query, Pageable pageable);
}
