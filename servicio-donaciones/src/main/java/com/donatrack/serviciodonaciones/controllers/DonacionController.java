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

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/donaciones")
class DonacionController {
  private final DonacionService donacionService;

  @PostMapping
  public ResponseEntity<DonacionEntranteDto> registrarDonacion(@Valid @RequestBody DonacionEntrantePostDto dto) {
    var donacion = donacionService.createDonacion(dto);

    return ResponseEntity.created(null).body(donacion);
  }
}
