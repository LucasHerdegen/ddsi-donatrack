package com.donatrack.serviciologistica.controllers;

import com.donatrack.serviciologistica.dtos.coordenadas.CoordenadaMensajeDto;
import com.donatrack.serviciologistica.dtos.coordenadas.CoordenadaRequestDto;
import com.donatrack.serviciologistica.dtos.coordenadas.SeguimientoDto;
import com.donatrack.serviciologistica.dtos.coordenadas.UbicacionCamionDto;
import com.donatrack.serviciologistica.services.CoordenadaService;
import com.donatrack.serviciologistica.services.TelemetriaService;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/telemetria")
@RequiredArgsConstructor
public class TelemetriaController
{
  private final CoordenadaService coordenadaService;
  private final TelemetriaService telemetriaService;

  @PostMapping("/camiones/{camionId}/coordenadas")
  public ResponseEntity<Void> recibirCoordenada(
      @PathVariable ObjectId camionId,
      @RequestBody CoordenadaRequestDto dto)
  {
    CoordenadaMensajeDto mensaje = new CoordenadaMensajeDto(camionId, dto.getLatitud(), dto.getLongitud());
    this.coordenadaService.publicar(mensaje);
    return ResponseEntity.status(HttpStatus.ACCEPTED).build();
  }

  @GetMapping("/dashboard")
  public ResponseEntity<List<UbicacionCamionDto>> getDashboard()
  {
    return ResponseEntity.ok(this.telemetriaService.getDashboard());
  }

  @GetMapping("/seguimiento/{entregaId}")
  public ResponseEntity<SeguimientoDto> getSeguimiento(@PathVariable ObjectId entregaId)
  {
    return ResponseEntity.ok(this.telemetriaService.getSeguimiento(entregaId));
  }
}
