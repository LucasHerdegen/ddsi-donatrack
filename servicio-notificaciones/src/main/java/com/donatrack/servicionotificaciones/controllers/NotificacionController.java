package com.donatrack.servicionotificaciones.controllers;

import com.donatrack.servicionotificaciones.dto.Security.JwtUser;
import com.donatrack.servicionotificaciones.dto.Security.JwtUserDto;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionDto;
import com.donatrack.servicionotificaciones.service.impl.NotificacionServicieImpl;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
        return service.enviarNotificaciones(id);
    }

    @PostMapping("/{id}")
    public List<NotificacionDto> verNotificaciones(@PathVariable Long id) {
        return service.enviarNotificaciones(id);
    }

    @PostMapping("/{id}/leer")
    public ResponseEntity<NotificacionDto> marcarComoLeida(@PathVariable Long id) {
        return ResponseEntity.ok(service.marcarComoLeida(id));
    }

    @PostMapping("/usuario/{usuarioId}/leer-todas")
    public ResponseEntity<Void> marcarTodasComoLeidas(@PathVariable Long usuarioId) {
        service.marcarTodasComoLeidas(usuarioId);
        return ResponseEntity.noContent().build();
    }

}
