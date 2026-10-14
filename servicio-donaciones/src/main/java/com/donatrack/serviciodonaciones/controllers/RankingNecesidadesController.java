package com.donatrack.serviciodonaciones.controllers;

import com.donatrack.serviciodonaciones.batch.AsignacionDonacionesJob;
import com.donatrack.serviciodonaciones.batch.BatchJobResult;
import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.AsignacionRankingRequestDto;
import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.RankingNecesidadesDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.security.SoloAdmin;
import com.donatrack.serviciodonaciones.services.RankingNecesidadesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@SoloAdmin
@RequiredArgsConstructor
@RestController
@RequestMapping({"/api/ranking", "/api/rankings"})
public class RankingNecesidadesController {

  private final RankingNecesidadesService rankingService;
  private final AsignacionDonacionesJob asignacionJob;

  @GetMapping("/{id}")
  public ResponseEntity<List<RankingNecesidadesDto>> getRankingsPorDonacion(@PathVariable Long id) {
    List<RankingNecesidadesDto> rankings = rankingService.getRankingsPorDonacion(id);
    return ResponseEntity.ok(rankings);
  }

  @PostMapping("/asignacion")
  public ResponseEntity<DonacionSegmentadaDto> asignarDonacion(
      @Valid @RequestBody AsignacionRankingRequestDto requestDto
  ) {
    DonacionSegmentadaDto resultado = rankingService.asignarDonacionANecesidad(
        requestDto.getDonacionId(),
        requestDto.getNecesidadMaterialId()
    );
    return ResponseEntity.ok(resultado);
  }

  @PostMapping("/ejecucion")
  public ResponseEntity<BatchJobResult> ejecutarAsignacion() {
    BatchJobResult resultado = asignacionJob.ejecutar();
    return ResponseEntity.ok(resultado);
  }

}