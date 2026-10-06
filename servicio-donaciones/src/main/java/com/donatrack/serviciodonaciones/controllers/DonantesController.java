package com.donatrack.serviciodonaciones.controllers;

import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonantePostDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.services.DonanteService;
import com.donatrack.serviciodonaciones.services.DonacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/donantes")
public class DonantesController
{
  private final DonanteService donanteService;
  private final DonacionService donacionService;

  @GetMapping
  public ResponseEntity<List<DonanteDto>> getDonantes()
  {
    var donantes = this.donanteService.getDonantes();

    return ResponseEntity.ok(donantes);
  }

  @GetMapping("/{id}")
  public ResponseEntity<DonanteDto> getDonante(@PathVariable Long id)
  {
    var donante = this.donanteService.getDonante(id);

    return ResponseEntity.ok(donante);
  }

  @GetMapping("/{id}/donaciones")
  public ResponseEntity<List<DonacionSegmentadaDto>> getDonacionesByDonanteId(@PathVariable Long id)
  {
    var donaciones = this.donacionService.getDonacionesByDonanteId(id);

    return ResponseEntity.ok(donaciones);
  }

  @PostMapping
  public ResponseEntity<DonanteDto> createDonante(@RequestBody DonantePostDto donantePostDto)
  {
    var donante = this.donanteService.createDonante(donantePostDto);

    URI location = ServletUriComponentsBuilder
        .fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(donante.getId())
        .toUri();

    return ResponseEntity.created(location).body(donante);
  }

  @PutMapping("/{id}")
  public ResponseEntity<DonanteDto> updateDonante(@PathVariable Long id, @RequestBody DonantePostDto donantePostDto)
  {
    var donante = this.donanteService.updateDonante(id, donantePostDto);

    return ResponseEntity.ok(donante);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteDonante(@PathVariable Long id)
  {
    this.donanteService.deleteDonante(id);

    return ResponseEntity.noContent().build();
  }
}
