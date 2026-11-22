package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EntidadBeneficiariaRepository extends JpaRepository<EntidadBeneficiaria, Long>
{
  @Query("SELECT e FROM EntidadBeneficiaria e WHERE " +
      "(:razonSocial IS NULL OR LOWER(e.razonSocial) LIKE LOWER(CONCAT('%', :razonSocial, '%')))")
  List<EntidadBeneficiaria> buscarPorFiltros(@Param("razonSocial") String razonSocial);

  @Query("SELECT e FROM EntidadBeneficiaria e JOIN e.necesidades n WHERE n.id = :necesidadId")
  java.util.Optional<EntidadBeneficiaria> findByNecesidadId(@Param("necesidadId") Long necesidadId);

  @Query("SELECT COALESCE(MAX(e.id), 0) FROM EntidadBeneficiaria e")
  Long findMaxId();
}

