package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DonacionSegmentadaRepository extends JpaRepository<DonacionSegmentada, Long> {
    List<DonacionSegmentada> findByTipoEstado(TipoEstadoDonacion tipoEstado);
    List<DonacionSegmentada> findByEntidadBeneficiariaId(Long entidadId);

    @Query("SELECT COUNT(d) FROM DonacionSegmentada d WHERE d.entidadBeneficiaria.id = :entidadId AND d.fechaIngreso >= :fecha")
    int contarDonacionesUltimoTrimestre(@Param("entidadId") Long entidadId, @Param("fecha") LocalDate fecha);
}
