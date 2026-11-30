package com.donatrack.servicionotificaciones.service.impl;

import com.donatrack.servicionotificaciones.domain.Notificacion;
import com.donatrack.servicionotificaciones.dto.Security.JwtUserDto;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionDto;
import com.donatrack.servicionotificaciones.repositories.NotificacionRepository;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@SuppressFBWarnings(
    value = "EI_EXPOSE_REP2",
    justification = "El repositorio es una dependencia inyectada por Spring."
)
@Service
public class NotificacionServicieImpl {

  private final NotificacionRepository repository;

  public NotificacionServicieImpl(NotificacionRepository repository) {
    this.repository = repository;
  }

  public List<NotificacionDto> enviarNotificaciones(Long id) {
    return repository.findByUsuarioId(id).stream()
        .sorted((a, b) -> {
          if (a.getFechaCreacion() == null && b.getFechaCreacion() == null) {
            return 0;
          }
          if (a.getFechaCreacion() == null) {
            return 1;
          }
          if (b.getFechaCreacion() == null) {
            return -1;
          }
          return b.getFechaCreacion().compareTo(a.getFechaCreacion());
        })
        .map(NotificacionDto::desde)
        .toList();
  }

  public NotificacionDto marcarComoLeida(Long notificacionId) {
    Notificacion notificacion = buscarPorId(notificacionId);
    notificacion.marcarComoLeida();
    Notificacion guardada = repository.save(notificacion);
    return NotificacionDto.desde(guardada);
  }

  public NotificacionDto marcarComoLeida(Long notificacionId, JwtUserDto user) {
    if (user == null || user.getId() == null) {
      throw new ResponseStatusException(
          HttpStatus.UNAUTHORIZED, "Se requiere autenticación para modificar notificaciones");
    }
    Notificacion notificacion = buscarPorId(notificacionId);
    if (!esAdmin(user)) {
      Long propietarioId = notificacion.getUsuario() != null
          ? notificacion.getUsuario().getId()
          : null;
      if (!Objects.equals(propietarioId, user.getId())) {
        throw new ResponseStatusException(
            HttpStatus.FORBIDDEN,
            "No tenés permiso para modificar notificaciones de otro usuario");
      }
    }
    notificacion.marcarComoLeida();
    Notificacion guardada = repository.save(notificacion);
    return NotificacionDto.desde(guardada);
  }

  public void marcarTodasComoLeidas(Long usuarioId) {
    List<Notificacion> notificaciones = repository.findByUsuarioId(usuarioId);
    for (Notificacion notificacion : notificaciones) {
      if (!notificacion.isLeida()) {
        notificacion.marcarComoLeida();
        repository.save(notificacion);
      }
    }
  }

  private Notificacion buscarPorId(Long notificacionId) {
    return repository.findById(notificacionId)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Notificación no encontrada con id: " + notificacionId));
  }

  private boolean esAdmin(JwtUserDto user) {
    if (user == null || user.getRol() == null) {
      return false;
    }
    String rolNormalizado = user.getRol().trim()
        .replaceFirst("^ROLE_", "")
        .toUpperCase(Locale.ROOT);
    return "ADMIN".equals(rolNormalizado) || "ADMINISTRADOR".equals(rolNormalizado);
  }
}
