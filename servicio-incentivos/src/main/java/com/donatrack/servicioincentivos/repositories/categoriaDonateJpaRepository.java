package com.donatrack.servicioincentivos.repositories;

import com.donatrack.servicioincentivos.domain.donante.CategoriaDonante;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import org.springframework.data.jpa.repository.JpaRepository;

public interface categoriaDonateJpaRepository extends JpaRepository<CategoriaDonante, Long> {

}
