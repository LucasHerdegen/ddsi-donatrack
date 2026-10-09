package com.donatrack.servicioincentivos.repositories;

import com.donatrack.servicioincentivos.domain.donante.CategoriaDonante;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface categoriaDonateJpaRepository extends JpaRepository<CategoriaDonante, Long> {
    List<CategoriaDonante> findAllByActivaTrueOrderByOrdenAsc();

    @Query("SELECT COALESCE(MAX(c.orden), 0) + 1 FROM CategoriaDonante c WHERE c.activa = true")
    Integer findSiguienteOrden();

    @Transactional
    @Modifying
    @Query("UPDATE CategoriaDonante c SET c.orden = c.orden + 1 WHERE c.orden >= :orden AND c.activa = true")
    void desplazarOrdenesDesde(@Param("orden") int orden);
}
