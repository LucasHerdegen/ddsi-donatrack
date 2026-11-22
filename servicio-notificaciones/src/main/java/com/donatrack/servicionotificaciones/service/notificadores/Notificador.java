package com.donatrack.servicionotificaciones.service.notificadores;

import com.donatrack.servicionotificaciones.domain.MedioDeContacto;
import com.donatrack.servicionotificaciones.domain.Notificacion;
import com.donatrack.servicionotificaciones.domain.TipoContacto;
import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.repositories.NotificacionRepository;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@SuppressFBWarnings("EI_EXPOSE_REP2")
public class Notificador {

  private final Map<TipoContacto, NotificacionEstrategias> notificadores = new HashMap<>();
  private final NotificacionRepository notificacionRepository;

  public Notificador(
      List<NotificacionEstrategias> notificadores,
      NotificacionRepository notificacionRepository) {
    notificadores.forEach(
        notificador -> this.notificadores.put(notificador.obtenerRegistro(), notificador));
    this.notificacionRepository = notificacionRepository;
  }

  @Transactional
  public Notificacion notificar(String mensaje, Usuario usuario, String titulo) {
    MedioDeContacto medioPrincipal = usuario.getGestorContactos() != null
        ? usuario.getGestorContactos().obtenerMedioPrincipal()
        : null;

    Notificacion notificacion = this.notificacionRepository.save(
        new Notificacion(mensaje, usuario, medioPrincipal, titulo));

    if (medioPrincipal == null) {
      log.info(
          "Notificación {} guardada en panel para usuario {} sin medio de contacto externo",
          notificacion.getId(),
          usuario.getId());
      return new Notificacion(notificacion);
    }

    NotificacionEstrategias estrategia = this.notificadores.get(medioPrincipal.getTipo());
    if (estrategia == null) {
      log.warn(
          "No hay estrategia configurada para medio {} (notificación {})",
          medioPrincipal.getTipo(),
          notificacion.getId());
      return new Notificacion(notificacion);
    }

    try {
      estrategia.enviar(medioPrincipal.getMedio(), mensaje, notificacion.getId());
    } catch (RuntimeException ex) {
      log.warn(
          "No se pudo despachar por canal externo {} la notificación {}: {}",
          medioPrincipal.getTipo(),
          notificacion.getId(),
          ex.getMessage());
    }

    return new Notificacion(notificacion);
  }
}
