package com.donatrack.servicionotificaciones.controllers;

import com.donatrack.servicionotificaciones.dto.Security.JwtUser;
import com.donatrack.servicionotificaciones.dto.Security.JwtUserDto;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionDto;
import com.donatrack.servicionotificaciones.service.impl.NotificacionServicieImpl;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@SuppressFBWarnings(
    value = "EI_EXPOSE_REP2",
    justification = "El servicio es una dependencia inyectada por Spring."
)
@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

  private final NotificacionServicieImpl service;

  public NotificacionController(NotificacionServicieImpl service) {
    this.service = service;
  }

  @GetMapping("/{id}")
  public List<NotificacionDto> verNotificaciones(
      @PathVariable Long id,
      @JwtUser JwtUserDto user) {
    validarAccesoUsuario(id, user);
    return service.enviarNotificaciones(id);
  }

  @PostMapping("/{id}")
  public List<NotificacionDto> verNotificacionesPost(
      @PathVariable Long id,
      @JwtUser JwtUserDto user) {
    validarAccesoUsuario(id, user);
    return service.enviarNotificaciones(id);
  }

  @PostMapping("/{id}/leer")
  public ResponseEntity<NotificacionDto> marcarComoLeida(
      @PathVariable Long id,
      @JwtUser JwtUserDto user) {
    if (user == null || user.getId() == null) {
      throw new ResponseStatusException(
          HttpStatus.UNAUTHORIZED, "Autenticación requerida para modificar notificaciones");
    }
    return ResponseEntity.ok(service.marcarComoLeida(id, user));
  }

  @PostMapping("/usuario/{usuarioId}/leer-todas")
  public ResponseEntity<Void> marcarTodasComoLeidas(
      @PathVariable Long usuarioId,
      @JwtUser JwtUserDto user) {
    validarAccesoUsuario(usuarioId, user);
    service.marcarTodasComoLeidas(usuarioId);
    return ResponseEntity.noContent().build();
  }

  private void validarAccesoUsuario(Long usuarioObjetivoId, JwtUserDto user) {
    if (user == null || user.getId() == null) {
      throw new ResponseStatusException(
          HttpStatus.UNAUTHORIZED, "Autenticación requerida para consultar notificaciones");
    }
    String rolNormalizado = user.getRol() == null
        ? ""
        : user.getRol().trim().replaceFirst("^ROLE_", "").toUpperCase(Locale.ROOT);
    if ("ADMIN".equals(rolNormalizado) || "ADMINISTRADOR".equals(rolNormalizado)) {
      return;
    }
    if (!Objects.equals(usuarioObjetivoId, user.getId())) {
      throw new ResponseStatusException(
          HttpStatus.FORBIDDEN,
          "No tenés permiso para consultar notificaciones de otro usuario");
    }
  }
}
