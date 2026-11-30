package com.donatrack.servicionotificaciones.repositories.inmemory;

import com.donatrack.servicionotificaciones.domain.Notificacion;
import com.donatrack.servicionotificaciones.repositories.NotificacionJpaRepository;
import com.donatrack.servicionotificaciones.repositories.NotificacionRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ImplNotificacionJpaRepository implements NotificacionRepository {

    private final NotificacionJpaRepository repository;

    public ImplNotificacionJpaRepository(NotificacionJpaRepository repository)
    {
        this.repository=repository;
    }
    @Override
    public Optional<Notificacion> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public java.util.List<Notificacion> findByUsuarioId(Long id) {
        return repository.findByUsuario_Id(id);
    }

    @Override
    public Notificacion save(Notificacion notificacion) {
        return repository.save(notificacion);
    }

    @Override
    public void delete(Notificacion notificacion) {
        repository.delete(notificacion);
    }

}
