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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@SuppressFBWarnings("EI_EXPOSE_REP2")
public class Notificador {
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

    MedioDeContacto medioPrincipal = usuario.getGestorContactos().obtenerMedioPrincipal();

    Notificacion notificacion = this.notificacionRepository.save(new Notificacion(mensaje, usuario,medioPrincipal,titulo));

    if (medioPrincipal.getNotificaionesRealizadas() != null) {
      medioPrincipal.getNotificaionesRealizadas().add(notificacion);
    }

    medioPrincipal.setUsuarioCreador(usuario);

    if (usuario.getNotificacionesRealizadas() != null) {
      usuario.getNotificacionesRealizadas().add(notificacion);
    }

    NotificacionEstrategias estrategia = this.notificadores.get(medioPrincipal.getTipo());

    estrategia.enviar(medioPrincipal.getMedio(), mensaje, notificacion.getId());

    return new Notificacion(notificacion);
  }
}
