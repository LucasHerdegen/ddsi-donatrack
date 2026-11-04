package com.donatrack.servicionotificaciones.events.listeners;

import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionCategoriaRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionInsignia;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionMisionRequest;
import com.donatrack.servicionotificaciones.service.ServiceNotificacionN8n;
import com.donatrack.servicionotificaciones.service.interfaces.IncentivosService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class IncentivoListener {

    private static final Logger log = LoggerFactory.getLogger(IncentivoListener.class);

    private final IncentivosService service;
    private final ServiceNotificacionN8n serviceNotificacionN8n;

    public IncentivoListener(IncentivosService service, ServiceNotificacionN8n serviceNotificacionN8n)
    {
        this.service = service;
        this.serviceNotificacionN8n = serviceNotificacionN8n;
    }

    @RabbitListener(queues = "${donatrack.events.queues.incentivos.mision.cumplida}")
    public void recibirMisionCumplida(NotificacionMisionRequest evento) {
        try {
            service.notificarMisionCumplida(evento);
        } catch (RuntimeException e) {
            log.error("No se pudo notificar la misión {} al usuario {}. El mensaje no será reintentado: {}",
                evento.getMision(), evento.getIdUsuario(), e.getMessage());
        }
    }

    @RabbitListener(queues = "${donatrack.events.queues.incentivos.categoria}")
    public void recibirCategoria(NotificacionCategoriaRequest evento) {
        try {
            service.notificarCambioCategoria(evento);
        } catch (RuntimeException e) {
            log.error("No se pudo notificar la categoría {} al usuario {}. El mensaje no será reintentado: {}",
                evento.getCategoria(), evento.getIdUsuario(), e.getMessage());
        }
    }

    @RabbitListener(queues = "${donatrack.events.queues.incentivos.insignia}")
    public void recibirInsignia(NotificacionInsignia evento) {
        try {
            service.notificarInsignia(evento);
        } catch (RuntimeException e) {
            log.warn("No se pudo notificar la insignia {} al usuario {}: {}",
                evento.getNombreInsignia(), evento.getIdUsuario(), e.getMessage());
        }
        try {
            serviceNotificacionN8n.publicar(evento);
            log.info("Insignia {} del usuario {} enviada a publicar", evento.getNombreInsignia(), evento.getIdUsuario());
        } catch (RuntimeException e) {
            log.warn("No se pudo publicar la insignia {} del usuario {} en la red social: {}",
                evento.getNombreInsignia(), evento.getIdUsuario(), e.getMessage());
        }
    }

}
