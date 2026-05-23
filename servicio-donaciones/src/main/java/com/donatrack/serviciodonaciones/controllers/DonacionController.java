package com.donatrack.serviciodonaciones.controllers;

import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntranteDto;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntrantePostDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
import com.donatrack.serviciodonaciones.services.DonacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/donaciones")
class DonacionController
{
  private final DonacionService donacionService;

  @PostMapping
  public ResponseEntity<DonacionEntranteDto> registrarDonacion(@Valid @RequestBody DonacionEntrantePostDto dto)
  {
    var donacion = donacionService.createDonacion(dto);

    URI location = ServletUriComponentsBuilder
        .fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(donacion.id())
        .toUri();

    return ResponseEntity.created(location).body(donacion);
  }

  @GetMapping("/{id}")
  public ResponseEntity<DonacionEntranteDto> getDonacion(@PathVariable Long id)
  {
    var donacion = this.donacionService.getDonacion(id);

    return ResponseEntity.ok(donacion);
  }

  @PostMapping("/{id}/transiciones")
  public ResponseEntity<DonacionSegmentadaDto> changeDonacionState(@PathVariable Long id, @Valid @RequestBody
  ComandoTransicionDto comandoTransicionDto)
  {
    var donacion = this.donacionService.changeDonacionState(id, comandoTransicionDto);

    return ResponseEntity.ok(donacion);
  }

  @GetMapping("/segmentadas")
  public ResponseEntity<List<DonacionSegmentadaDto>> getDonacionesSegmentada()
  {
    var donacion = this.donacionService.getDonacionesSegmentadas();

    return ResponseEntity.ok(donacion);
  }

  @PostMapping("{id}/confirmar/asignacion/{entidadId}")
  public ResponseEntity<DonacionSegmentadaDto> confirmarAsignacion(@PathVariable Long id, @PathVariable Long entidadId)
  {
    var donacion = this.donacionService.confirmarAsignacion(id, entidadId);

    return ResponseEntity.ok(donacion);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<DonacionEntranteDto> deleteDonacionEntrante(@PathVariable Long id)
  {
    var donacion = this.donacionService.deleteDonacionEntrante(id);

    return ResponseEntity.ok(donacion);
  }
}
