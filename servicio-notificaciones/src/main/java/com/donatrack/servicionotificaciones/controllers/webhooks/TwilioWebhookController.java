package com.donatrack.servicionotificaciones.controllers.webhooks;

import com.donatrack.servicionotificaciones.dto.webhooks.TwilioEstadoMensajeRequest;
import com.donatrack.servicionotificaciones.service.interfaces.TwilioWebhookService;
import jakarta.websocket.server.PathParam;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/api/notificaciones/estados")
class TwilioWebhookController {
  private final TwilioWebhookService service;

  public TwilioWebhookController(TwilioWebhookService service) {
    this.service = service;
  }

  @PostMapping("/mensajes/{idNotificacion}")
  public ResponseEntity<Void> postEstadoMensaje(@PathParam("idNotificacion") Long idNotificacion, @RequestBody TwilioEstadoMensajeRequest estado) {
    this.service.cambiarEstado(idNotificacion, estado);
    return ResponseEntity.ok().build();
  }
}
