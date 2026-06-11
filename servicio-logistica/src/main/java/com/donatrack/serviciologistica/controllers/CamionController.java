package com.donatrack.serviciologistica.controllers;

import com.donatrack.serviciologistica.dtos.camiones.CamionDto;
import com.donatrack.serviciologistica.services.CamionService;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.util.UriComponentsBuilder;

@Component
@RequestMapping("/api/camion")
class CamionController {
  private final CamionService camionService;

  public CamionController(CamionService camionService) {
    this.camionService = camionService;
  }

  @GetMapping("/{id}")
  public ResponseEntity<CamionDto> getCamion(@PathVariable Long id) {
    CamionDto camion = this.camionService.obtenerCamion(id);
    return ResponseEntity.ok(camion);
  }

  @PostMapping
  public ResponseEntity<Void> postCamion(@RequestBody CamionDto requestCamionDto) {
    this.camionService.crearCamion(requestCamionDto);
    URI uri = UriComponentsBuilder.fromUriString("/api/camion").build().toUri();
    return ResponseEntity.created(uri).build();
  }

  @PatchMapping("/{id}")
  public ResponseEntity<Void> patchCamion(@PathVariable Long id, @RequestBody CamionDto requestCamionDto) {
    this.camionService.modificarCamion(id, requestCamionDto);
    return ResponseEntity.noContent().build();
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteCamion(@PathVariable Long id) {
    this.camionService.eliminarCamion(id);
    return ResponseEntity.noContent().build();
  }
}
