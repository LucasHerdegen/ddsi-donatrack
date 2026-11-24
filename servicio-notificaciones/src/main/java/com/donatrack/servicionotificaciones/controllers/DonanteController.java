package com.donatrack.servicionotificaciones.controllers;


import com.donatrack.servicionotificaciones.Security.SoloAdmin;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionCategoriaRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionDonacionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionInsignia;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionMisionRequest;
import com.donatrack.servicionotificaciones.service.interfaces.DonanteService;
import com.donatrack.servicionotificaciones.service.interfaces.IncentivosService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@SoloAdmin
@RestController
@RequestMapping("/api/notificaciones/donante")
public class DonanteController {
  private final DonanteService service;
  private final IncentivosService incentivosService;

  public DonanteController(DonanteService service, IncentivosService incentivosService) {
    this.service = service;
    this.incentivosService = incentivosService;
  }
  @PostMapping("/donaciones")
  public ResponseEntity<Void> postDonaciones(@RequestBody NotificacionDonacionRequest donacion) {
    service.notificarDonacion(donacion);
    return ResponseEntity.ok().build();
  }

  @PostMapping("/asignaciones")
  public ResponseEntity<Void> postAsignaciones(@RequestBody NotificacionAsignacionRequest asignacion) {
    service.notificarAsignacion(asignacion);
    return ResponseEntity.ok().build();
  }

  @PostMapping("/misiones")
  public ResponseEntity<Void> postMisiones(@RequestBody NotificacionMisionRequest mision) {
    service.notificarMisionCumplida(mision);
    return ResponseEntity.ok().build();
  }

  @PostMapping("/categorias")
  public ResponseEntity<Void> postCategorias(@RequestBody NotificacionCategoriaRequest categoria) {
    service.notificarCambioCategoria(categoria);
    return ResponseEntity.ok().build();
  }

  @PostMapping("/insignia")
  public ResponseEntity<Void> postInsignia(@RequestBody NotificacionInsignia insignia) {
    incentivosService.notificarInsignia(insignia);
    return ResponseEntity.ok().build();
  }
}
