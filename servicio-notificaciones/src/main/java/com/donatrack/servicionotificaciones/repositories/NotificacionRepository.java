package com.donatrack.servicionotificaciones.repositories;

import com.donatrack.servicionotificaciones.domain.Notificacion;
import java.util.List;
import java.util.Optional;

public interface NotificacionRepository {
  Optional<Notificacion> findById(Long id);
  List<Notificacion> findByUsuarioId(Long idUsuario);
  Notificacion save(Notificacion notificacion);
  void delete(Notificacion notificacion);
}
