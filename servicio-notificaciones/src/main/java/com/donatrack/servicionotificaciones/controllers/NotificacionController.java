package com.donatrack.servicionotificaciones.controllers;

import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionDto;
import com.donatrack.servicionotificaciones.service.impl.NotificacionServicieImpl;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    private final NotificacionServicieImpl service;

    public NotificacionController(NotificacionServicieImpl service) {
        this.service = service;
    }

    @PostMapping("/{id}")
    public List<NotificacionDto> verNotificaciones(@PathVariable Long id)
    {
        return service.enviarNotificaciones(id);
    }

}
