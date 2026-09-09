package com.donatrack.servicionotificaciones.repositories;

import com.donatrack.servicionotificaciones.domain.MedioDeContacto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedioDeContactoJpaRepository extends JpaRepository<MedioDeContacto,Long> {
}
