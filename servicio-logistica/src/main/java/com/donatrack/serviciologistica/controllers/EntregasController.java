package com.donatrack.serviciologistica.controllers;

import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.dtos.entregas.EntregaConfirmadaDto;
import com.donatrack.serviciologistica.dtos.entregas.EntregaDto;
import com.donatrack.serviciologistica.dtos.entregas.EntregaFallidaRequestDto;
import com.donatrack.serviciologistica.dtos.rutas.RutaDiariaDto;
import com.donatrack.serviciologistica.services.EntregasService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/entregas")
public class EntregasController {
  private final EntregasService entregasService;

  @GetMapping("/diarias/hoy")
  public ResponseEntity<List<RutaDiariaDto>> obtenerRutasDiariasHoy() {
    var rutas = this.entregasService.obtenerRutasDiarias(LocalDate.now());
    return ResponseEntity.status(HttpStatus.OK).body(rutas);
  }

  @PostMapping("/diarias/{id}/traslado")
  public ResponseEntity<?> empezarTraslado(@PathVariable ObjectId id) {
    this.entregasService.empezarTraslado(id);

    return ResponseEntity.status(HttpStatus.OK).body("Los estados de las entregas fueron actualizados con exito");
  }

  @PostMapping("/{id}/fotos")
  public ResponseEntity<EntregaDto> cargarFotos(@PathVariable Long id,
      @Valid @RequestBody EntregaConfirmadaDto entregaConfirmadaDto) {
    var entregaDto = this.entregasService.cargarFotos(id, entregaConfirmadaDto);
    return ResponseEntity.status(HttpStatus.OK).body(entregaDto);
  }

  @GetMapping
  public ResponseEntity<?> obtenerEntregasPorEstado(@RequestParam TipoEstado tipoEstado) {
    var entregas = this.entregasService.obtenerEntregasPorEstado(tipoEstado);

    return ResponseEntity.status(HttpStatus.OK).body(entregas);
  }

  @PostMapping("/{id}/falla")
  public ResponseEntity<?> registrarFalla(@PathVariable Long id,
      @RequestBody(required = false) EntregaFallidaRequestDto request) {
    String motivo = request != null ? request.getMotivo() : null;
    var entrega = this.entregasService.registrarFalla(id, motivo);

    return ResponseEntity.status(HttpStatus.OK).body(entrega);
  }

  @PostMapping("/{id}/deposito")
  public ResponseEntity<?> regresarDeposito(@PathVariable Long id) {
    var entrega = this.entregasService.regresarDeposito(id);

    return ResponseEntity.status(HttpStatus.OK).body(entrega);
  }
}
