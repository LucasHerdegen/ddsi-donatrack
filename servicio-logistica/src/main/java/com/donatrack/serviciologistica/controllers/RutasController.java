package com.donatrack.serviciologistica.controllers;

import com.donatrack.serviciologistica.services.HMACService;
import com.donatrack.serviciologistica.services.RutaInboxService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhook/rutas")
@SuppressFBWarnings(
    value = "EI_EXPOSE_REP2",
    justification = "ObjectMapper es un componente singleton administrado por Spring"
)
public class RutasController {

  private final ObjectMapper objectMapper;
  private final RutaInboxService rutaInboxService;
  private final HMACService hmacService;

  public RutasController(
      RutaInboxService rutaInboxService,
      HMACService hmacService,
      ObjectMapper objectMapper) {
    this.rutaInboxService = rutaInboxService;
    this.hmacService = hmacService;
    this.objectMapper = objectMapper;
  }

  @PostMapping
  public ResponseEntity<Void> postRutas(
      @RequestHeader(value = "X-Signature", required = false) String autorizacion,
      @RequestBody String body) {
    boolean formatoValido = autorizacion != null && autorizacion.matches("^sha256=.+$");
    if (!formatoValido || !this.hmacService.validar(autorizacion.split("=")[1], body)) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    try {
      JsonNode rootNode = this.objectMapper.readTree(body);
      String requestId = rootNode.path("request_id").asText(null);
      String eventType = rootNode.path("event_type").asText(null);

      if (requestId == null || requestId.isBlank()) {
        return ResponseEntity.badRequest().build();
      }

      this.rutaInboxService.registrarWebhook(requestId, eventType, body, autorizacion);
      return ResponseEntity.ok().build();
    } catch (JsonProcessingException e) {
      return ResponseEntity.badRequest().build();
    }
  }
}
