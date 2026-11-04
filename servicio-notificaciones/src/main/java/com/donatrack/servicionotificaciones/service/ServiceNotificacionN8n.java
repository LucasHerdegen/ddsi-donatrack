package com.donatrack.servicionotificaciones.service;

import com.donatrack.servicionotificaciones.events.EventoInsigniaGanada;
import com.donatrack.servicionotificaciones.clients.N8nWebHook;
import org.springframework.stereotype.Service;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionInsignia;

@Service
public class ServiceNotificacionN8n {
  private final N8nWebHook n8nWebHook;

  public ServiceNotificacionN8n(N8nWebHook n8nWebHook) {
    this.n8nWebHook = n8nWebHook;
  }

  public void enviar(EventoInsigniaGanada evento) {
    NotificacionInsignia dto = new NotificacionInsignia();
    dto.setIdUsuario(evento.getIdUsuario());
    dto.setDescripcion(evento.getDescripcion());
    dto.setNombreDonante(evento.getNombreDonante());
    dto.setNombreInsignia(evento.getNombreInsignia());
    dto.setFotoInsignia(evento.getFotoInsignia());
    n8nWebHook.enviarInsignia(dto);
  }

  public void publicar(NotificacionInsignia insignia) {
    n8nWebHook.enviarInsignia(insignia);
  }
}
