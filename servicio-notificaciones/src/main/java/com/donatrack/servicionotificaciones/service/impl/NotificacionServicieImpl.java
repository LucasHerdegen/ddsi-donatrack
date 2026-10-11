package com.donatrack.servicionotificaciones.service.impl;

import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionDto;
import com.donatrack.servicionotificaciones.repositories.NotificacionRepository;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.springframework.stereotype.Service;

import java.util.List;
@SuppressFBWarnings(
        value = "EI_EXPOSE_REP2",
        justification = "El repositorio es una dependencia inyectada por Spring."
)
@Service
public class NotificacionServicieImpl {

    private final NotificacionRepository repository;

    public NotificacionServicieImpl(NotificacionRepository repository)
    {
        this.repository=repository;
    }

    public List<NotificacionDto> enviarNotificaciones(Long id)
    {
        return repository.findByUsuarioId(id).stream()
                .map(NotificacionDto::desde)
                .toList();
    }
}
