package com.donatrack.serviciodonaciones.controllers;

import com.donatrack.serviciodonaciones.dtos.DonacionEntranteDto;
import com.donatrack.serviciodonaciones.dtos.DonacionEntrantePostDto;
import com.donatrack.serviciodonaciones.services.DonacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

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

    if (donacion == null)
      return ResponseEntity.notFound().build();

    URI location = ServletUriComponentsBuilder
        .fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(donacion.id())
        .toUri();

    return ResponseEntity.created(location).body(donacion);
  }
}
