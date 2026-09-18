package com.donatrack.servicionotificaciones.controllers;

import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionEntregaFallida;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionEntregaRealizada;
import com.donatrack.servicionotificaciones.service.interfaces.DonanteService;
import com.donatrack.servicionotificaciones.service.interfaces.EntidadBeneficiariaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notificaciones/EntregaFallida")
public class EntregaFallidaController {
    private final DonanteService donanteService;
    private final EntidadBeneficiariaService entidadBeneficiariaService;
    public EntregaFallidaController(DonanteService donanteService, EntidadBeneficiariaService entidadBeneficiariaService)
    {
        this.donanteService = donanteService;
        this.entidadBeneficiariaService = entidadBeneficiariaService;
    }
    public ResponseEntity<Void> postEntregaRealizadaDonante(@RequestBody NotificacionEntregaRealizada notificacion) {
        donanteService.notificarEntrega(notificacion);
        return ResponseEntity.ok().build();
    }
    public ResponseEntity<Void> postEntregaFallidaEntidad(@RequestBody NotificacionEntregaFallida notificacion) {
        entidadBeneficiariaService.notificarEntregaFallida(notificacion);
        return ResponseEntity.ok().build();
    }
}
