package com.donatrack.serviciodonaciones.controllers;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.SugerenciaAsignacion;
import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.SugerenciaAsignacionDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.services.SugerenciaAsignacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/sugerencias/asignacion")
public class SugerenciaAsignacionController {
  private final SugerenciaAsignacionService sugerenciaService;

  @GetMapping("/{id}")
  public ResponseEntity<SugerenciaAsignacionDto> getSugerencia(@PathVariable Long id)
  {
    var sugerencia = this.sugerenciaService.getSugerencia(id);

    return ResponseEntity.ok(sugerencia);
  }
}
