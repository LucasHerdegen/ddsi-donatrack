package com.donatrack.servicionotificaciones.repositories.inmemory;

import com.donatrack.servicionotificaciones.domain.Notificacion;
import com.donatrack.servicionotificaciones.repositories.NotificacionRepository;
import com.donatrack.servicionotificaciones.utils.GeneradorID;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

//@Repository
public class InMemoryNotificacionRepository implements NotificacionRepository {
  private final List<Notificacion> notificaciones = new ArrayList<>();
  private final GeneradorID generadorIds = new GeneradorID();

  @Override
  public Optional<Notificacion> findById(Long id) {
    return this.notificaciones.stream().filter(n -> n.getId().equals(id)).findFirst();
  }

  @Override
  public List<Notificacion> findByUsuarioId(Long idUsuario) {
    return this.notificaciones.stream()
        .filter(n -> n.getUsuario().getId().equals(idUsuario))
        .toList();
  }

  @Override
  public Notificacion save(Notificacion notificacion) {
    if (notificacion.getId() == null) {
      notificacion.setId(this.generadorIds.siguiente());
      this.notificaciones.add(notificacion);
      return notificacion;
    }

    this.delete(notificacion);
    this.notificaciones.add(notificacion);
    return notificacion;
  }

  @Override
  public void delete(Notificacion notificacion) {
    if (notificacion.getId() == null) {
      return;
    }
    this.notificaciones.removeIf(n -> n.getId().equals(notificacion.getId()));
  }
}
