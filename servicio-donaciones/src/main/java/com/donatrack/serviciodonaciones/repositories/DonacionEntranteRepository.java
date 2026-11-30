package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaQuery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DonacionEntranteRepository extends JpaRepository<DonacionEntrante, Long> {
    
    @Query("SELECT de FROM DonacionEntrante de JOIN de.donacionesSegmentadas ds WHERE ds.id = :segmentadaId")
    Optional<DonacionEntrante> findByDonacionSegmentadaId(@Param("segmentadaId") Long segmentadaId);

    @Query(value = "SELECT ds, e.donante, e.descripcion FROM DonacionEntrante e " +
                   "JOIN e.donacionesSegmentadas ds " +
                   "WHERE (:#{#query.estado} IS NULL OR ds.tipoEstado = :#{#query.estado}) " +
                   "AND (:#{#query.donanteId} IS NULL OR e.donante.id = :#{#query.donanteId}) " +
                   "AND (:#{#query.categoriaId} IS NULL OR ds.subcategoria.categoria.id = :#{#query.categoriaId}) " +
                   "AND (:#{#query.subcategoriaIds} IS NULL OR ds.subcategoria.id IN :#{#query.subcategoriaIds}) " +
                   "AND (:#{#query.anio} IS NULL OR EXISTS (" +
                   "  SELECT 1 FROM ds.historialEstados h " +
                   "  WHERE h.nombre = 'ENTREGADA' " +
                   "  AND YEAR(h.fecha) = :#{#query.anio} " +
                   "  AND (:#{#query.mes} IS NULL OR MONTH(h.fecha) = :#{#query.mes})" +
                   ")) " +
                   "ORDER BY ds.id DESC",
           countQuery = "SELECT count(ds) FROM DonacionEntrante e " +
                        "JOIN e.donacionesSegmentadas ds " +
                        "WHERE (:#{#query.estado} IS NULL OR ds.tipoEstado = :#{#query.estado}) " +
                        "AND (:#{#query.donanteId} IS NULL OR e.donante.id = :#{#query.donanteId}) " +
                        "AND (:#{#query.categoriaId} IS NULL OR ds.subcategoria.categoria.id = :#{#query.categoriaId}) " +
                        "AND (:#{#query.subcategoriaIds} IS NULL OR ds.subcategoria.id IN :#{#query.subcategoriaIds}) " +
                        "AND (:#{#query.anio} IS NULL OR EXISTS (" +
                        "  SELECT 1 FROM ds.historialEstados h " +
                        "  WHERE h.nombre = 'ENTREGADA' " +
                        "  AND YEAR(h.fecha) = :#{#query.anio} " +
                        "  AND (:#{#query.mes} IS NULL OR MONTH(h.fecha) = :#{#query.mes})" +
                        "))")
    Page<Object[]> findSegmentadasConFiltros(@Param("query") DonacionSegmentadaQuery query, Pageable pageable);

}
