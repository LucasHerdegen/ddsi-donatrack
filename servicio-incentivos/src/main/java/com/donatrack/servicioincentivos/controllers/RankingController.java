package com.donatrack.servicioincentivos.controllers;

import com.donatrack.servicioincentivos.dto.PaginaRankingResponse;
import com.donatrack.servicioincentivos.dto.RankingExistentes;
import com.donatrack.servicioincentivos.dto.RankingQuery;
import com.donatrack.servicioincentivos.dto.RankingResponse;
import com.donatrack.servicioincentivos.dto.Top3Request;
import com.donatrack.servicioincentivos.dto.Top3Response;
import com.donatrack.servicioincentivos.security.SoloAdmin;
import com.donatrack.servicioincentivos.services.RankingService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@SoloAdmin
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/ranking")
public class RankingController {

  private final RankingService rankingService;

  @GetMapping({"", "/existentes"})
  public ResponseEntity<List<RankingExistentes>> getExistentes() {
    return ResponseEntity.ok(rankingService.getExistentes());
  }

  @GetMapping("/{anio}/{mes}")
  public ResponseEntity<PaginaRankingResponse> getRanking(
      @PathVariable int anio,
      @PathVariable int mes,
      @ModelAttribute RankingQuery query) {
    return ResponseEntity.ok(
        PaginaRankingResponse.desde(rankingService.getRanking(anio, mes, query)));
  }

  @PostMapping("/{anio}/{mes}")
  public ResponseEntity<Void> guardarRanking(
      @PathVariable int anio,
      @PathVariable int mes,
      @Valid @RequestBody RankingResponse ranking) {
    rankingService.guardarRanking(anio, mes, ranking);
    return ResponseEntity.ok().build();
  }

  @PostMapping("/{anio}/{mes}/calcular")
  public ResponseEntity<RankingResponse> calcularRanking(
      @PathVariable int anio,
      @PathVariable int mes) {
    return ResponseEntity.ok(rankingService.calcularYGuardarRanking(anio, mes));
  }

  @PostMapping("/top3")
  public ResponseEntity<Void> guardarTop3(@Valid @RequestBody Top3Request request) {
    rankingService.guardarTop3(request);
    return ResponseEntity.ok().build();
  }

  @GetMapping("/top3/{anio}/{mes}")
  public ResponseEntity<Top3Response> getTop3(@PathVariable int anio, @PathVariable int mes) {
    return ResponseEntity.ok(rankingService.getTop3(anio, mes));
  }
}
