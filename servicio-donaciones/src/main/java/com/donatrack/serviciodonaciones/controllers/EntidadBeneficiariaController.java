package com.donatrack.serviciodonaciones.controllers;

import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.DonacionesAsignadasDto;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaDto;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaRequestDto;
import com.donatrack.serviciodonaciones.security.SoloAdmin;
import com.donatrack.serviciodonaciones.services.implem.EntidadBeneficiariaService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/entidades-beneficiarias")
public class EntidadBeneficiariaController {

  private final EntidadBeneficiariaService service;

  @PostMapping
  public ResponseEntity<EntidadBeneficiariaDto> crearEntidad(
      @Valid @RequestBody EntidadBeneficiariaRequestDto dto) {
    var entidad = service.crear(dto);
    URI location = ServletUriComponentsBuilder
        .fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(entidad.getId())
        .toUri();
    return ResponseEntity.created(location).body(entidad);
  }

  @GetMapping("/{id}")
  public ResponseEntity<EntidadBeneficiariaDto> getEntidad(@PathVariable Long id) {
    return ResponseEntity.ok(service.getById(id));
  }

  @GetMapping
  public ResponseEntity<List<EntidadBeneficiariaDto>> getAll(
      @RequestParam(required = false) String razonSocial) {
    List<EntidadBeneficiariaDto> entidades = service.getAll(razonSocial);
    return ResponseEntity.ok(entidades);
  }

  @PutMapping("/{id}")
  public ResponseEntity<EntidadBeneficiariaDto> update(
      @PathVariable Long id,
      @Valid @RequestBody EntidadBeneficiariaRequestDto dto) {
    return ResponseEntity.ok(service.update(id, dto));
  }

  @SoloAdmin
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/{idEntidad}/donaciones")
  public ResponseEntity<List<DonacionesAsignadasDto>> getDonacionesAsignadas(
      @PathVariable Long idEntidad,
      @RequestParam(required = false) Integer page,
      @RequestParam(required = false) Integer size) {
    return ResponseEntity.ok(service.getDonacionesAsignadas(idEntidad, page, size));
  }
}