package com.donatrack.servicionotificaciones.controllers;

import com.donatrack.servicionotificaciones.dto.medios.GetMediosRequest;
import com.donatrack.servicionotificaciones.dto.medios.MedioContactoRequest;
import com.donatrack.servicionotificaciones.dto.medios.MedioContactoResponse;
import com.donatrack.servicionotificaciones.service.interfaces.MediosContactoService;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/notificaciones/usuarios/medios")
class MediosContactoController {
  private final MediosContactoService service;

  public MediosContactoController(MediosContactoService service) {
    this.service = service;
  }

  @PostMapping
  public ResponseEntity<MedioContactoResponse> postMedioContacto(@RequestBody MedioContactoRequest medio) {
    MedioContactoResponse medioContactoResponse = this.service.crear(medio);
    URI uri = UriComponentsBuilder.fromUriString("/donante/medios").build().toUri();
    return ResponseEntity.created(uri).body(medioContactoResponse);
  }

  @GetMapping
  public ResponseEntity<List<MedioContactoResponse>> getMedioContactos(@RequestBody GetMediosRequest idDonante) {
    var contactos = this.service.obtener(idDonante);
    return ResponseEntity.ok(contactos);
  }

}
