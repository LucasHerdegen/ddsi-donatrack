package com.donatrack.servicionotificaciones.controllers;

import com.donatrack.servicionotificaciones.dto.Security.JwtUser;
import com.donatrack.servicionotificaciones.dto.Security.JwtUserDto;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionDto;
import com.donatrack.servicionotificaciones.service.impl.NotificacionServicieImpl;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@SuppressFBWarnings(
        value = "EI_EXPOSE_REP2",
        justification = "El servicio es una dependencia inyectada por Spring."
)
@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    private final NotificacionServicieImpl service;

    public NotificacionController(NotificacionServicieImpl service) {
        this.service = service;
    }

    @GetMapping ("/{id}")
    public List<NotificacionDto> verNotificaciones(@PathVariable Long id, @JwtUser JwtUserDto user)
    {
        if (!id.equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No podés consultar las notificaciones"
            );
        }
    @GetMapping("/{id}")
    public List<NotificacionDto> verNotificacionesGet(@PathVariable Long id) {
        return service.enviarNotificaciones(id);
    }

    @PostMapping("/{id}")
    public List<NotificacionDto> verNotificaciones(@PathVariable Long id) {
        return service.enviarNotificaciones(id);
    }

}
