package com.donatrack.serviciologistica.controllers;

import com.donatrack.serviciologistica.dtos.webhook.RequestWebhookBase;
import com.donatrack.serviciologistica.dtos.webhook.RequestWebhookError;
import com.donatrack.serviciologistica.dtos.webhook.RequestWebhookSuccess;
import com.donatrack.serviciologistica.services.HMACService;
import com.donatrack.serviciologistica.services.RutasService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/api/webhook/rutas")
class RutasController {
  private final ObjectMapper objectMapper;
  private final RutasService rutasService;
  private final HMACService hmacService;

  public RutasController(RutasService rutasService, HMACService hmacService, ObjectMapper objectMapper) {
    this.rutasService = rutasService;
    this.hmacService = hmacService;
    this.objectMapper = objectMapper;
  }


  @PostMapping
  public ResponseEntity<Void> postRutas(@RequestHeader("X-Signature") String autorizacion, @RequestBody String body) {
    boolean formatoValido = autorizacion.matches("^sha256=.+$");
    if (!formatoValido || !this.hmacService.validar(autorizacion.split("=")[1], body)) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
    try {
      RequestWebhookBase requestWebhookBase = objectMapper.readValue(body, RequestWebhookBase.class);
      if (requestWebhookBase instanceof RequestWebhookError) {
        this.rutasService.gestionarRutasErroneas((RequestWebhookError) requestWebhookBase);
      }
      if  (requestWebhookBase instanceof RequestWebhookSuccess) {
        this.rutasService.gestionarRutasExitosas((RequestWebhookSuccess) requestWebhookBase);
      }
    } catch (JsonProcessingException e) {
      return ResponseEntity.badRequest().build();
    }

    return ResponseEntity.ok().build();
  }
}
