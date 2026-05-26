package com.donatrack.servicionotificaciones.controllers;


import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionCategoriaRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionDonacionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionMisionRequest;
import com.donatrack.servicionotificaciones.events.EventoInsigniaGanada;
import com.donatrack.servicionotificaciones.service.ServiceNotificacionN8n;
import com.donatrack.servicionotificaciones.service.interfaces.DonanteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/donante")
public class DonanteController {
  private final DonanteService service;
  private final ServiceNotificacionN8n serviceNotificacionN8n;

  public DonanteController(DonanteService service, ServiceNotificacionN8n serviceNotificacionN8n) {
    this.service = service;
    this.serviceNotificacionN8n = serviceNotificacionN8n;
  }

  @PostMapping("/donaciones")
  public ResponseEntity<Void> postDonaciones(@RequestBody NotificacionDonacionRequest donacion) {
    service.notificarDonacion(donacion);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/asignaciones")
  public ResponseEntity<Void> postAsignaciones(@RequestBody NotificacionAsignacionRequest asignacion) {
    service.notificarAsignacion(asignacion);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/misiones")
  public ResponseEntity<Void> postMisiones(@RequestBody NotificacionMisionRequest mision) {
    service.notificarMisionCumplida(mision);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/categorias")
  public ResponseEntity<Void> postCategorias(@RequestBody NotificacionCategoriaRequest categoria) {
    service.notificarCambioCategoria(categoria);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/insignia")
  public ResponseEntity<Void> postInsignia(@RequestBody EventoInsigniaGanada insignia) {
    this.serviceNotificacionN8n.enviar(insignia);
    return ResponseEntity.ok().build();
  }
}
