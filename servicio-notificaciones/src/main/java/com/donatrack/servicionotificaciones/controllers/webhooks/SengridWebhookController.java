package com.donatrack.servicionotificaciones.controllers.webhooks;

import com.donatrack.servicionotificaciones.dto.webhooks.SendgridEstadoEmailRequest;
import com.donatrack.servicionotificaciones.service.interfaces.SendgridWebhookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/api/notificaciones/estados")
class SengridWebhookController {
  private final SendgridWebhookService service;

  public SengridWebhookController(SendgridWebhookService service) {
    this.service = service;
  }


  @PostMapping("/email")
  public ResponseEntity<Void> postEstadoEmail(@RequestBody SendgridEstadoEmailRequest estadoEmail) {
    this.service.cambiarEstado(estadoEmail);
    return ResponseEntity.ok().build();
  }
}
