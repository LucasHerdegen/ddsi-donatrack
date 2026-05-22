package com.donatrack.servicioincentivos.controllers;

import com.donatrack.servicioincentivos.dto.CategoriaDonanteResponse;
import com.donatrack.servicioincentivos.dto.DonanteParaRankingResponse;
import com.donatrack.servicioincentivos.dto.InsigniaResponse;
import com.donatrack.servicioincentivos.dto.InsigniaVisibilidadRequest;
import com.donatrack.servicioincentivos.dto.MetricasDonanteResponse;
import com.donatrack.servicioincentivos.dto.MisionResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import com.donatrack.servicioincentivos.services.DonanteService;

@RequiredArgsConstructor
@RestController
@RequestMapping("/donantes")
public class DonanteController {

  private final DonanteService donanteService;

  @GetMapping
  public List<DonanteParaRankingResponse> getDonantes() {
    return donanteService.getDonantesParaRanking();
  }

  @GetMapping("/{id}/metricas")
  public MetricasDonanteResponse getMetricas(@PathVariable Long id) {
    // TODO: llamar al service
    return null;
  }

  @GetMapping("/{id}/categoria")
  public ResponseEntity<CategoriaDonanteResponse> getCategoria(@PathVariable Long id) {
    return ResponseEntity.ok(donanteService.getCategoria(id));
  }

  @GetMapping("/{id}/misiones")
  public List<MisionResponse> getMisiones(@PathVariable Long id) {
    // TODO: llamar al service
    return null;
  }

  @GetMapping("/{id}/insignias")
  public List<InsigniaResponse> getInsignias(@PathVariable Long id) {
    // TODO: llamar al service
    return null;
  }

  @PatchMapping("/{id}/insignias/visibilidad")
  public ResponseEntity<String> actualizarVisibilidadInsignias(
      @PathVariable Long id,
      @RequestBody InsigniaVisibilidadRequest request) {
    donanteService.actualizarVisibilidadInsignias(id, request);
    return ResponseEntity.ok("Visibilidad de insignias actualizada a: " + request.visible());
  }
}
