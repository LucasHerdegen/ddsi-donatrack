package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DonacionEntranteRepository extends JpaRepository<DonacionEntrante, Long> {
    
    @Query("SELECT de FROM DonacionEntrante de JOIN de.donacionesSegmentadas ds WHERE ds.id = :segmentadaId")
    Optional<DonacionEntrante> findByDonacionSegmentadaId(@Param("segmentadaId") Long segmentadaId);

}
