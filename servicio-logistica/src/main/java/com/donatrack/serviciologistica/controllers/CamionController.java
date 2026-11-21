package com.donatrack.serviciologistica.controllers;

import com.donatrack.serviciologistica.dtos.camiones.CamionDto;
import com.donatrack.serviciologistica.dtos.camiones.CamionQuery;
import com.donatrack.serviciologistica.dtos.camiones.RequestCreacionCamion;
import com.donatrack.serviciologistica.security.SoloAdmin;
import com.donatrack.serviciologistica.services.CamionService;
import java.net.URI;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@SoloAdmin
@RestController
@RequestMapping("/api/camiones")
public class CamionController {
  private final CamionService camionService;

  public CamionController(CamionService camionService) {
    this.camionService = camionService;
  }

  @GetMapping
  public ResponseEntity<Page<CamionDto>> getCamiones(@ModelAttribute CamionQuery query)
  {
    Page<CamionDto> camiones = this.camionService.obtenerCamiones(query);
    return ResponseEntity.ok(camiones);
  }

  @GetMapping("/{id}")
  public ResponseEntity<CamionDto> getCamion(@PathVariable ObjectId id) {
    CamionDto camion = this.camionService.obtenerCamion(id);
    return ResponseEntity.ok(camion);
  }

  @PostMapping
  public ResponseEntity<Void> postCamion(@RequestBody RequestCreacionCamion requestCamionDto) {
    this.camionService.crearCamion(requestCamionDto);
    URI uri = UriComponentsBuilder.fromUriString("/api/camion").build().toUri();
    return ResponseEntity.created(uri).build();
  }

  @PatchMapping("/{id}")
  public ResponseEntity<Void> patchCamion(@PathVariable ObjectId id, @RequestBody CamionDto requestCamionDto) {
    this.camionService.modificarCamion(id, requestCamionDto);
    return ResponseEntity.noContent().build();
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteCamion(@PathVariable ObjectId id) {
    this.camionService.eliminarCamion(id);
    return ResponseEntity.noContent().build();
  }
}
