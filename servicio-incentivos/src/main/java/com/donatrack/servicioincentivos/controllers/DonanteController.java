package com.donatrack.servicioincentivos.controllers;

import com.donatrack.servicioincentivos.domain.donante.CategoriaDonante;
import com.donatrack.servicioincentivos.dto.CategoriaDonanteResponse;
import com.donatrack.servicioincentivos.dto.CrearCategoriaRequest;
import com.donatrack.servicioincentivos.dto.DonacionResponse;
import com.donatrack.servicioincentivos.dto.DonanteParaRankingResponse;
import com.donatrack.servicioincentivos.dto.InsigniaResponse;
import com.donatrack.servicioincentivos.dto.InsigniaVisibilidadRequest;
import com.donatrack.servicioincentivos.dto.InsigniaVisibilidadResponse;
import com.donatrack.servicioincentivos.dto.MetricasDonanteResponse;
import com.donatrack.servicioincentivos.dto.MisionResponse;
import com.donatrack.servicioincentivos.security.AutorizacionDonanteUtil;
import com.donatrack.servicioincentivos.security.SoloAdmin;
import com.donatrack.servicioincentivos.services.DonanteService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/donantes")
public class DonanteController {

  private final DonanteService donanteService;

  @SoloAdmin
  @GetMapping("/para-ranking/{anio}/{mes}")
  public List<DonanteParaRankingResponse> getDonantesParaRanking(
      @PathVariable int anio,
      @PathVariable int mes) {
    return donanteService.getDonantesParaRanking(anio, mes);
  }

  @GetMapping("/{id}/metricas")
  public ResponseEntity<MetricasDonanteResponse> getMetricas(
      @PathVariable Long id, HttpServletRequest request) {
    AutorizacionDonanteUtil.validarAccesoDonante(request, id);
    return ResponseEntity.ok(donanteService.getMetricas(id));
  }

  @GetMapping("/{id}/historial")
  public ResponseEntity<List<DonacionResponse>> getHistorial(
      @PathVariable Long id, HttpServletRequest request) {
    AutorizacionDonanteUtil.validarAccesoDonante(request, id);
    return ResponseEntity.ok(donanteService.getHistorial(id));
  }

  @GetMapping("/{id}/categoria")
  public ResponseEntity<List<CategoriaDonanteResponse>> getCategoria(
      @PathVariable Long id, HttpServletRequest request) {
    AutorizacionDonanteUtil.validarAccesoDonante(request, id);
    return ResponseEntity.ok(donanteService.getCategoria(id));
  }

  @SoloAdmin
  @PostMapping("/categoria")
  public ResponseEntity<CategoriaDonante> crearCategoria(
      @Valid @RequestBody CrearCategoriaRequest request,
      @RequestParam(required = false) Integer orden) {
    return ResponseEntity.ok(donanteService.agregarCategoria(request.nombre(), orden));
  }

  @GetMapping("/{id}/mision")
  public ResponseEntity<MisionResponse> getMision(
      @PathVariable Long id, HttpServletRequest request) {
    AutorizacionDonanteUtil.validarAccesoDonante(request, id);
    return ResponseEntity.ok(donanteService.getMision(id));
  }

  @GetMapping("/{id}/insignias")
  public ResponseEntity<List<InsigniaResponse>> getInsignias(
      @PathVariable Long id, HttpServletRequest request) {
    AutorizacionDonanteUtil.validarAccesoDonante(request, id);
    return ResponseEntity.ok(donanteService.getInsignias(id));
  }

  @GetMapping("/{id}/insignias/visibilidad")
  public ResponseEntity<InsigniaVisibilidadResponse> getVisibilidadInsignias(
      @PathVariable Long id, HttpServletRequest request) {
    AutorizacionDonanteUtil.validarAccesoDonante(request, id);
    return ResponseEntity.ok(
        new InsigniaVisibilidadResponse(donanteService.getVisibilidadInsignias(id)));
  }

  @PatchMapping("/{id}/insignias/visibilidad")
  public ResponseEntity<String> actualizarVisibilidadInsignias(
      @PathVariable Long id,
      @Valid @RequestBody InsigniaVisibilidadRequest request,
      HttpServletRequest httpRequest) {
    AutorizacionDonanteUtil.validarModificacionDonante(httpRequest, id);
    donanteService.actualizarVisibilidadInsignias(id, request);
    return ResponseEntity.ok("Visibilidad de insignias actualizada a: " + request.visible());
  }
}
