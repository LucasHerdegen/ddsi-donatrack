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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@SuppressFBWarnings("EI_EXPOSE_REP2")
public class Notificador {
  private static final Logger log = LoggerFactory.getLogger(Notificador.class);
  private final Map<TipoContacto, NotificacionEstrategias> notificadores = new HashMap<>();
  private final NotificacionRepository notificacionRepository;

  public Notificador(List<NotificacionEstrategias> notificadores, NotificacionRepository notificacionRepository) {
    notificadores.forEach(
        notificador -> this.notificadores.put(notificador.obtenerRegistro(), notificador)
    );
    this.notificacionRepository = notificacionRepository;
  }

  @Transactional
  public Notificacion notificar(String mensaje, Usuario usuario, String titulo) {

    MedioDeContacto medioPrincipal = usuario.getGestorContactos() != null
        ? usuario.getGestorContactos().obtenerMedioPrincipal()
        : null;

    Notificacion notificacion = this.notificacionRepository.save(new Notificacion(mensaje, usuario, medioPrincipal, titulo));

    if (usuario.getNotificacionesRealizadas() != null) {
      usuario.getNotificacionesRealizadas().add(notificacion);
    }

    if (medioPrincipal != null) {
      if (medioPrincipal.getNotificaionesRealizadas() != null) {
        medioPrincipal.getNotificaionesRealizadas().add(notificacion);
      }

      medioPrincipal.setUsuarioCreador(usuario);

      NotificacionEstrategias estrategia = this.notificadores.get(medioPrincipal.getTipo());
      if (estrategia != null) {
        try {
          estrategia.enviar(medioPrincipal.getMedio(), mensaje, notificacion.getId());
        } catch (RuntimeException ex) {
          log.warn("No se pudo enviar la notificación {} por {}: {}",
              notificacion.getId(), medioPrincipal.getTipo(), ex.getMessage());
        }
      }
    } else {
      log.info("Notificación {} guardada en panel para usuario {} sin medio de contacto externo",
          notificacion.getId(), usuario.getId());
    }

    return new Notificacion(notificacion);
  }
}
