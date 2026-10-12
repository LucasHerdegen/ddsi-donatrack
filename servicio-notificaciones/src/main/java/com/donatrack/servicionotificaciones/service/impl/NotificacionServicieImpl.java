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
                .sorted((a, b) -> {
                    if (a.getFechaCreacion() == null && b.getFechaCreacion() == null) return 0;
                    if (a.getFechaCreacion() == null) return 1;
                    if (b.getFechaCreacion() == null) return -1;
                    return b.getFechaCreacion().compareTo(a.getFechaCreacion());
                })
                .map(NotificacionDto::desde)
                .toList();
    }
}
