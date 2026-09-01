package com.donatrack.serviciodonaciones.controllers;

import com.donatrack.serviciodonaciones.batch.AsignacionDonacionesJob;
import com.donatrack.serviciodonaciones.batch.BatchJobResult;
import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.RankingNecesidadesDto;
import com.donatrack.serviciodonaciones.services.RankingNecesidadesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/rankings")
public class RankingNecesidadesController {

  private final RankingNecesidadesService rankingService;
  private final AsignacionDonacionesJob asignacionJob;

  @GetMapping("/{id}")
  public ResponseEntity<RankingNecesidadesDto> getRanking(@PathVariable Long id) {
    RankingNecesidadesDto ranking = rankingService.getRanking(id);
    return ResponseEntity.ok(ranking);
  }

  @PostMapping("/ejecutar")
  public ResponseEntity<BatchJobResult> ejecutarAsignacion() {
    BatchJobResult resultado = asignacionJob.ejecutar();
    return ResponseEntity.ok(resultado);
  }
}