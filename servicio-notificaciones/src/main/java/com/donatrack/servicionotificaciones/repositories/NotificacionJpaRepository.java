package com.donatrack.servicionotificaciones.repositories;

import com.donatrack.servicionotificaciones.domain.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificacionJpaRepository extends JpaRepository<Notificacion, Long> {
}
