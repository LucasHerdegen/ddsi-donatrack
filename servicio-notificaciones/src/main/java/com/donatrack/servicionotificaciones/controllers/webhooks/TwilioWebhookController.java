package com.donatrack.servicionotificaciones.controllers.webhooks;

import com.donatrack.servicionotificaciones.Security.ValidadorWebhookNotificaciones;
import com.donatrack.servicionotificaciones.dto.webhooks.TwilioEstadoMensajeRequest;
import com.donatrack.servicionotificaciones.service.interfaces.TwilioWebhookService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@SuppressFBWarnings(
    value = "EI_EXPOSE_REP2",
    justification = "Dependencias singleton administradas por Spring."
)
@RestController
@RequestMapping("/api/notificaciones/estados")
class TwilioWebhookController {
  private final TwilioWebhookService service;
  private final ValidadorWebhookNotificaciones validadorWebhook;
  private final ObjectMapper objectMapper;

  public TwilioWebhookController(
      TwilioWebhookService service,
      ValidadorWebhookNotificaciones validadorWebhook,
      ObjectMapper objectMapper) {
    this.service = service;
    this.validadorWebhook = validadorWebhook;
    this.objectMapper = objectMapper;
  }

  @PostMapping("/mensajes/{idNotificacion}")
  public ResponseEntity<Void> postEstadoMensaje(
      @PathVariable("idNotificacion") Long idNotificacion,
      @RequestHeader(value = "X-Signature", required = false) String firma,
      @RequestBody String body) {
    if (!this.validadorWebhook.validarTwilio(firma, body)) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
    try {
      TwilioEstadoMensajeRequest estado =
          this.objectMapper.readValue(body, TwilioEstadoMensajeRequest.class);
      this.service.cambiarEstado(idNotificacion, estado);
      return ResponseEntity.ok().build();
    } catch (JsonProcessingException ex) {
      return ResponseEntity.badRequest().build();
    }
  }
}
