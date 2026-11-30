package com.donatrack.servicionotificaciones.repositories;

import com.donatrack.servicionotificaciones.domain.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificacionJpaRepository extends JpaRepository<Notificacion, Long> {
    List<Notificacion> findByUsuario_Id(Long id);
}
