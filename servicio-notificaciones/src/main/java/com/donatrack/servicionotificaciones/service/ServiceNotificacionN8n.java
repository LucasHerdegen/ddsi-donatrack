package com.donatrack.servicionotificaciones.service;

import com.donatrack.servicionotificaciones.Events.EventoInsigniaGanada;
import com.donatrack.servicionotificaciones.clients.N8nWebHook;
import org.springframework.stereotype.Service;
import com.donatrack.servicionotificaciones.dto.NotificacionInsignia;

@Service
public class ServiceNotificacionN8n {
    private final N8nWebHook n8nWebHook;

    public ServiceNotificacionN8n(N8nWebHook n8nWebHook){
        this.n8nWebHook = n8nWebHook;
    }

    public void enviar (EventoInsigniaGanada evento) {
        NotificacionInsignia dto= new NotificacionInsignia();
        dto.setDescripcion(evento.getDescripcion());
        dto.setNombreDonante(evento.getNombreDonante());
        dto.setNombreInsignia(evento.getNombreInsignia());
        n8nWebHook.enviarInsignia(dto);
    }
}
