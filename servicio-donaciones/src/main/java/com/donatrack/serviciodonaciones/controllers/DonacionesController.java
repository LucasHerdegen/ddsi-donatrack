package com.donatrack.serviciodonaciones.controllers;

import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntranteDto;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntrantePostDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaQuery;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
import com.donatrack.serviciodonaciones.exceptions.UnauthorizedAccessException;
import com.donatrack.serviciodonaciones.security.JwtUser;
import com.donatrack.serviciodonaciones.security.JwtUserDto;
import com.donatrack.serviciodonaciones.security.SoloAdmin;
import com.donatrack.serviciodonaciones.services.DonacionService;
import jakarta.validation.Valid;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/donaciones")
class DonacionesController {
  private final DonacionService donacionService;

  @SoloAdmin
  @PostMapping
  public ResponseEntity<DonacionEntranteDto> registrarDonacion(
      @Valid @RequestBody DonacionEntrantePostDto dto) {
    var donacion = donacionService.createDonacion(dto);

    URI location = ServletUriComponentsBuilder
        .fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(donacion.id())
        .toUri();

    return ResponseEntity.created(location).body(donacion);
  }

  @GetMapping("/{id}")
  public ResponseEntity<DonacionEntranteDto> getDonacion(@PathVariable Long id) {
    var donacion = this.donacionService.getDonacion(id);
    return ResponseEntity.ok(donacion);
  }

  @SoloAdmin
  @PostMapping("/segmentadas/{id}/transiciones")
  public ResponseEntity<DonacionSegmentadaDto> changeDonacionState(
      @JwtUser JwtUserDto user,
      @PathVariable Long id,
      @Valid @RequestBody ComandoTransicionDto comandoTransicionDto) {
    String rol = user == null || user.getRol() == null
        ? ""
        : user.getRol().trim().replaceFirst("^ROLE_", "");
    if (!"ADMIN".equalsIgnoreCase(rol) && !"ADMINISTRADOR".equalsIgnoreCase(rol)) {
      throw new UnauthorizedAccessException("User is not an administrator");
    }

    var donacion = this.donacionService.changeDonacionState(id, comandoTransicionDto);
    return ResponseEntity.ok(donacion);
  }

  @GetMapping("/segmentadas")
  public ResponseEntity<Page<DonacionSegmentadaDto>> getDonacionesSegmentada(
      @ModelAttribute DonacionSegmentadaQuery query) {
    var donaciones = this.donacionService.getDonacionesSegmentadas(query);
    return ResponseEntity.ok(donaciones);
  }

  @SoloAdmin
  @DeleteMapping("/{id}")
  public ResponseEntity<DonacionEntranteDto> deleteDonacionEntrante(@PathVariable Long id) {
    var donacion = this.donacionService.deleteDonacionEntrante(id);
    return ResponseEntity.ok(donacion);
  }
}
