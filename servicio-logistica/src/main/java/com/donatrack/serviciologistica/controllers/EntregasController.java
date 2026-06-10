package com.donatrack.serviciologistica.controllers;

import com.donatrack.serviciologistica.dtos.entregas.EntregaConfirmadaDto;
import com.donatrack.serviciologistica.services.EntregasService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/entregas")
public class EntregasController
{
  private final EntregasService entregasService;

  @PostMapping("/diarias/{id}/traslado")
  public ResponseEntity<?> empezarTraslado(@PathVariable Long id)
  {
    this.entregasService.empezarTraslado(id);

    return ResponseEntity.status(HttpStatus.OK).body("Los estados de las entregas fueron actualizados con exito");
  }

  @PostMapping("/{id}/confirmacion")
  public ResponseEntity<?> confirmarEntrega(@PathVariable Long id)
  {
    this.entregasService.confirmarEntrega(id);

    return ResponseEntity.status(HttpStatus.OK).body("La entrega fue confirmada exitosamente");
  }

  @PostMapping("/{id}/fotos")
  public ResponseEntity<?> cargarFotos(@PathVariable Long id, @RequestBody EntregaConfirmadaDto entregaConfirmadaDto)
  {
    this.entregasService.cargarFotos(id, entregaConfirmadaDto);

    return ResponseEntity.status(HttpStatus.OK).body("Las fotos fueron cargadas con exito");
  }
}
