package com.donatrack.servicioincentivos.controllers;

import com.donatrack.servicioincentivos.dto.DonacionEntregadaRequest;
import com.donatrack.servicioincentivos.dto.DonacionEventoRequest;
import com.donatrack.servicioincentivos.dto.DonacionResponse;
import com.donatrack.servicioincentivos.services.DonanteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/donaciones")
public class DonacionController {

  private final DonanteService donanteService;

  @PostMapping
  public ResponseEntity<DonacionResponse> recibirEventoDonacion(@RequestBody DonacionEventoRequest request) {
    return ResponseEntity.ok(donanteService.procesarEventoDonacion(request));
  }

  @PatchMapping("/{donacionId}/entregado")
  public ResponseEntity<Void> recibirDonacionEntregada(
      @PathVariable Long donacionId,
      @RequestBody DonacionEntregadaRequest request) {
    donanteService.procesarDonacionEntregada(donacionId, request);
    return ResponseEntity.ok().build();
  }
}
