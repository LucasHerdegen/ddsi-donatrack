package com.donatrack.servicionotificaciones.controllers;

import com.donatrack.servicionotificaciones.Security.SoloAdmin;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.service.interfaces.EntidadBeneficiariaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@SoloAdmin
@RestController
@RequestMapping("/api/notificaciones/entidad-beneficiaria")
class EntidadBeneficiariaController {
  private final EntidadBeneficiariaService service;

  public EntidadBeneficiariaController(EntidadBeneficiariaService service) {
    this.service = service;
  }


  @PostMapping("/asignaciones")
  public ResponseEntity<Void> crearAsignacion(@RequestBody NotificacionAsignacionRequest asignacion) {
    service.crearAsignacion(asignacion);
    return ResponseEntity.ok().build();
  }
}
