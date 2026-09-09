package com.donatrack.servicionotificaciones.events.listeners;

import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionEntregaEnTraslado;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionEntregaFallida;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionEntregaRealizada;
import com.donatrack.servicionotificaciones.service.ServiceNotificacionN8n;
import com.donatrack.servicionotificaciones.service.interfaces.DonanteService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class DonacionListener {
    private final DonanteService service;

    public DonacionListener(DonanteService service) {
        this.service = service;
    }

    @RabbitListener(queues = "notificaciones.donacion.asignacion.queue")
    public void recibirDonacionAsignada(NotificacionAsignacionRequest evento) {
        service.notificarAsignacion(evento);
    }

    @RabbitListener(queues = "notificaciones.donacion.traslado.queue")
    public void recibirDonacionEnTraslado(NotificacionEntregaEnTraslado evento) {service.notificarEnTraslado(evento);}

    @RabbitListener(queues = "notificaciones.donacion.entregada.queue")
    public void recibirDonacionEntregada(NotificacionEntregaRealizada evento) {
        service.notificarEntrega(evento);
    }

    @RabbitListener(queues = "notificaciones.donacion.fallida.queue")
    public void recibirDonacionFallida(NotificacionEntregaFallida evento) {
        service.notificarEntregaFallida(evento);
    }
}
