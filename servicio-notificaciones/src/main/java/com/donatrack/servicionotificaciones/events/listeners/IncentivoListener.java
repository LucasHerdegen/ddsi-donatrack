package com.donatrack.servicionotificaciones.events.listeners;

import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionCategoriaRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionInsignia;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionMisionRequest;
import com.donatrack.servicionotificaciones.service.interfaces.IncentivosService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class IncentivoListener {

    private final IncentivosService service ;

    public IncentivoListener(IncentivosService service)
    {
        this.service=service;
    }

    @RabbitListener(queues = "${donatrack.events.queues.incentivos.mision.cumplida}")
    public void recibirMisionCumplida(NotificacionMisionRequest evento) {
        service.notificarMisionCumplida(evento);
    }

    @RabbitListener(queues = "${donatrack.events.queues.incentivos.categoria}")
    public void recibirCategoria(NotificacionCategoriaRequest evento) {
        service.notificarCambioCategoria(evento);
    }

    @RabbitListener(queues = "${donatrack.events.queues.incentivos.insignia}")
    public void recibirInsignia(NotificacionInsignia evento) {
        service.notificarInsignia(evento);
    }

}
