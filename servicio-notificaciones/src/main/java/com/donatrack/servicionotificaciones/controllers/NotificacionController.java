package com.donatrack.servicionotificaciones.controllers;

import com.donatrack.servicionotificaciones.Events.EventoInsigniaGanada;
import com.donatrack.servicionotificaciones.domain.MedioDeContacto;
import com.donatrack.servicionotificaciones.domain.Notificacion;
import com.donatrack.servicionotificaciones.domain.TipoContacto;
import com.donatrack.servicionotificaciones.dto.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.dto.NotificacionCategoriaRequest;
import com.donatrack.servicionotificaciones.dto.NotificacionMisionRequest;
import com.donatrack.servicionotificaciones.service.ServiceNotificacionN8n;
import com.donatrack.servicionotificaciones.service.ServicioNotificaciones;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notificaciones")
public class NotificacionController {

    private final ServicioNotificaciones servicioNotificaciones;
    private final ServiceNotificacionN8n serviceNotificacionN8n;

    public NotificacionController(
            ServicioNotificaciones servicioNotificaciones,
            ServiceNotificacionN8n serviceNotificacionN8n
    ) {
        this.servicioNotificaciones = servicioNotificaciones;
        this.serviceNotificacionN8n=serviceNotificacionN8n;
    }

    @PostMapping("/asignacion")
    public String notificarAsignacion(
            @RequestBody NotificacionAsignacionRequest request
    ) {

        MedioDeContacto medio =
                new MedioDeContacto(
                        request.getMedio(),
                        TipoContacto.valueOf(request.getTipo())
                );

        String mensaje =
                "Tu donación fue asignada a "
                        + request.getEntidad();

        Notificacion notificacion =
                new Notificacion(
                        medio,
                        mensaje,
                        false
                );

        servicioNotificaciones.notificar(notificacion);

        return "Notificación enviada correctamente";
    }

    @PostMapping("/mision")
    public String notificarMision(
            @RequestBody NotificacionMisionRequest request
    ) {

        MedioDeContacto medio =
                new MedioDeContacto(
                        request.getMedio(),
                        TipoContacto.valueOf(request.getTipo())
                );

        String mensaje =
                "¡Felicitaciones! Completaste la misión: "
                        + request.getMision();

        Notificacion notificacion =
                new Notificacion(
                        medio,
                        mensaje,
                        false
                );

        servicioNotificaciones.notificar(notificacion);

        return "Notificación de misión enviada";
    }

    @PostMapping("/categoria")
    public String notificarCategoria(
            @RequestBody NotificacionCategoriaRequest request
    ) {

        MedioDeContacto medio =
                new MedioDeContacto(
                        request.getMedio(),
                        TipoContacto.valueOf(request.getTipo())
                );

        String mensaje =
                "¡Felicitaciones! Ascendiste a categoría "
                        + request.getCategoria();

        Notificacion notificacion =
                new Notificacion(
                        medio,
                        mensaje,
                        false
                );

        servicioNotificaciones.notificar(notificacion);

        return "Notificación de categoría enviada";
    }

    @PostMapping("/insignia")
    public ResponseEntity<Void> notificarInsignia(
            @RequestBody EventoInsigniaGanada evento
    ) {
        System.out.println("Insignia recibida");
        serviceNotificacionN8n.enviar(evento);
        return ResponseEntity.ok().build();
    }

}