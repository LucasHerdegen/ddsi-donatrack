package com.donatrack.servicionotificaciones.service.impl;

import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificationRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.TipoUser;
import com.donatrack.servicionotificaciones.exceptions.UsuarioNullException;
import com.donatrack.servicionotificaciones.repositories.UsuarioRepository;
import com.donatrack.servicionotificaciones.service.notificadores.Notificador;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuariosServiceImpl {
  private static final Logger log = LoggerFactory.getLogger(UsuariosServiceImpl.class);

  private final UsuarioRepository usuarioRepository;
  private final Notificador notificador;

  @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Inyeccion de dependencias de Spring")
  public UsuariosServiceImpl(Notificador notificador, UsuarioRepository usuarioRepository) {
    this.notificador = notificador;
    this.usuarioRepository = usuarioRepository;
  }

  @Transactional
  public void notificar(NotificationRequest notification) {
    if (notification == null) {
      throw new UsuarioNullException("El ID de usuario es obligatorio para notificar");
    }

    String mensaje = (notification.mensaje() != null && !notification.mensaje().isBlank())
        ? notification.mensaje()
        : "Nueva notificación esperando";
    String titulo = resolverTitulo(mensaje);

    if (notification.tipo() == TipoUser.ADMIN && notification.idUsuario() == null) {
      List<Usuario> admins = this.usuarioRepository.findAdministradores();
      if (admins == null || admins.isEmpty()) {
        log.warn("No se encontraron usuarios ADMIN para notificar: {}", mensaje);
        return;
      }
      for (Usuario admin : admins) {
        enviarAUsuario(mensaje, admin, titulo, notification.origenMasivo());
      }
      return;
    }

    if (notification.idUsuario() == null) {
      throw new UsuarioNullException("El ID de usuario es obligatorio para notificar");
    }

    Usuario usuario = this.usuarioRepository.findById(notification.tipo(), notification.idUsuario())
        .orElseGet(() -> {
          Usuario nuevo = new Usuario();
          nuevo.setId(notification.idUsuario());
          return this.usuarioRepository.save(nuevo);
        });

    enviarAUsuario(mensaje, usuario, titulo, notification.origenMasivo());
  }

  private void enviarAUsuario(
      String mensaje,
      Usuario usuario,
      String titulo,
      Boolean origenMasivo) {
    if (Boolean.TRUE.equals(origenMasivo)) {
      this.notificador.notificar(mensaje, usuario, titulo, true);
    } else {
      this.notificador.notificar(mensaje, usuario, titulo);
    }
  }

  private String resolverTitulo(String mensaje) {
    String lower = mensaje.toLowerCase(Locale.ROOT);
    if (lower.contains("en camino") || lower.contains("traslado")) {
      return "Entrega en camino";
    }
    if (lower.contains("problema")
        || lower.contains("no se pudo")
        || lower.contains("fallida")
        || lower.contains("incidente")) {
      return "Problema con la entrega";
    }
    if (lower.contains("entregada") || lower.contains("confirmada")) {
      return "Entrega confirmada";
    }
    if (lower.contains("bienvenid") || lower.contains("cuenta")) {
      return "¡Bienvenido a DonaTrack!";
    }
    if (lower.contains("asignad")) {
      return "Donación asignada";
    }
    if (lower.contains("insignia")) {
      return "Nueva insignia";
    }
    if (lower.contains("misión") || lower.contains("mision")) {
      return "Misión completada";
    }
    if (lower.contains("categoría") || lower.contains("categoria")) {
      return "Cambio de categoría";
    }
    return "Nueva notificación";
  }
}
