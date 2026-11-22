package com.donatrack.servicioincentivos.controllers;

import com.donatrack.servicioincentivos.dto.DonacionEntregadaRequest;
import com.donatrack.servicioincentivos.dto.DonacionEventoRequest;
import com.donatrack.servicioincentivos.dto.DonacionResponse;
import com.donatrack.servicioincentivos.security.SoloAdmin;
import com.donatrack.servicioincentivos.services.DonacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@SoloAdmin
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/donaciones")
public class DonacionController {

  private final DonacionService donacionService;

  @PostMapping
  public ResponseEntity<DonacionResponse> recibirEventoDonacion(@RequestBody DonacionEventoRequest request) {
    return ResponseEntity.ok(donacionService.procesarEventoDonacion(request));
  }

  @PatchMapping("/{donacionId}/entregado")
  public ResponseEntity<Void> recibirDonacionEntregada(
      @PathVariable Long donacionId,
      @RequestBody DonacionEntregadaRequest request) {
    donacionService.procesarDonacionEntregada(donacionId, request);
    return ResponseEntity.ok().build();
  }
}
