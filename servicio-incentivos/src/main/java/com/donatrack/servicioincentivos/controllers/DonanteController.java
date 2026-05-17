package com.donatrack.servicioincentivos.controllers;

import com.donatrack.servicioincentivos.dto.CategoriaDonanteResponse;
import com.donatrack.servicioincentivos.dto.InsigniaResponse;
import com.donatrack.servicioincentivos.dto.InsigniaVisibilidadRequest;
import com.donatrack.servicioincentivos.dto.MetricasDonanteResponse;
import com.donatrack.servicioincentivos.dto.MisionResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/donantes")
public class DonanteController {

  @GetMapping("/{id}/metricas")
  public MetricasDonanteResponse getMetricas(@PathVariable Long id) {
    // TODO: llamar al service
    return null;
  }

  @GetMapping("/{id}/categoria")
  public CategoriaDonanteResponse getCategoria(@PathVariable Long id) {
    // TODO: llamar al service
    return null;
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

  @PatchMapping("/{id}/insignias/{insigniaId}/visibilidad")
  public void actualizarVisibilidadInsignia(
      @PathVariable Long id,
      @PathVariable Long insigniaId,
      @RequestBody InsigniaVisibilidadRequest request) {
    // TODO: llamar al service
  }
}
