package com.donatrack.serviciologistica.controllers;

import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.dtos.entregas.EntregaConfirmadaDto;
import com.donatrack.serviciologistica.dtos.entregas.EntregaDto;
import com.donatrack.serviciologistica.dtos.entregas.EntregaFallidaRequestDto;
import com.donatrack.serviciologistica.dtos.entregas.FotoEntregaDto;
import com.donatrack.serviciologistica.dtos.rutas.PlanificacionAceptadaDto;
import com.donatrack.serviciologistica.dtos.rutas.RutaChoferDto;
import com.donatrack.serviciologistica.dtos.rutas.RutaDiariaDto;
import com.donatrack.serviciologistica.security.RolesPermitidos;
import com.donatrack.serviciologistica.security.SoloAdmin;
import com.donatrack.serviciologistica.security.UsuarioAutenticadoJwt;
import com.donatrack.serviciologistica.services.EntregasService;
import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/entregas")
public class EntregasController {
  private final EntregasService entregasService;

  @GetMapping("/diarias/hoy")
  public ResponseEntity<List<RutaDiariaDto>> obtenerRutasDiariasHoy() {
    List<RutaDiariaDto> rutas = this.entregasService.obtenerRutasDiarias(LocalDate.now());
    return ResponseEntity.status(HttpStatus.OK).body(rutas);
  }

  @RolesPermitidos({"CHOFER", "ADMIN"})
  @GetMapping("/diarias/panel")
  public ResponseEntity<List<RutaChoferDto>> obtenerRutasChofer() {
    List<RutaChoferDto> rutas = this.entregasService.obtenerRutasChofer();
    return ResponseEntity.status(HttpStatus.OK).body(rutas);
  }

  @RolesPermitidos({"CHOFER", "ADMIN"})
  @PostMapping("/diarias/{id}/traslado")
  public ResponseEntity<String> empezarTraslado(@PathVariable ObjectId id) {
    this.entregasService.empezarTraslado(id);

    return ResponseEntity.status(HttpStatus.OK)
        .body("Los estados de las entregas fueron actualizados con exito");
  }

  @RolesPermitidos({"ENTIDAD_BENEFICIARIA", "ADMIN"})
  @PostMapping("/{id}/fotos")
  public ResponseEntity<EntregaDto> cargarFotos(
      @PathVariable Long id,
      @Valid @RequestBody EntregaConfirmadaDto entregaConfirmadaDto,
      @RequestAttribute(value = "jwtClaims", required = false) Claims claims) {
    EntregaDto entregaDto = this.entregasService.cargarFotos(
        id, entregaConfirmadaDto, UsuarioAutenticadoJwt.desdeClaims(claims));
    return ResponseEntity.status(HttpStatus.OK).body(entregaDto);
  }

  @GetMapping("/{id}/fotos/{index}")
  public ResponseEntity<byte[]> obtenerFoto(@PathVariable Long id, @PathVariable int index) {
    FotoEntregaDto foto = this.entregasService.obtenerFoto(id, index);
    if (foto.esUrlExterna()) {
      return ResponseEntity.status(HttpStatus.FOUND)
          .location(URI.create(foto.urlExterna()))
          .cacheControl(CacheControl.maxAge(Duration.ofDays(1)).cachePublic())
          .build();
    }
    return ResponseEntity.ok()
        .contentType(MediaType.parseMediaType(foto.contentType()))
        .cacheControl(CacheControl.maxAge(Duration.ofDays(1)).cachePublic())
        .body(foto.contenido());
  }

  @SoloAdmin
  @GetMapping
  public ResponseEntity<List<EntregaDto>> obtenerEntregasPorEstado(
      @RequestParam TipoEstado tipoEstado) {
    List<EntregaDto> entregas = this.entregasService.obtenerEntregasPorEstado(tipoEstado);

    return ResponseEntity.status(HttpStatus.OK).body(entregas);
  }

  @RolesPermitidos({"CHOFER", "ENTIDAD_BENEFICIARIA", "ADMIN"})
  @PostMapping("/{id}/falla")
  public ResponseEntity<EntregaDto> registrarFalla(
      @PathVariable Long id,
      @Valid @RequestBody EntregaFallidaRequestDto request,
      @RequestAttribute(value = "jwtClaims", required = false) Claims claims) {
    EntregaDto entrega = this.entregasService.registrarFalla(
        id, request.motivo(), UsuarioAutenticadoJwt.desdeClaims(claims));

    return ResponseEntity.status(HttpStatus.OK).body(entrega);
  }

  @SoloAdmin
  @PostMapping("/{id}/deposito")
  public ResponseEntity<EntregaDto> regresarDeposito(@PathVariable Long id) {
    EntregaDto entrega = this.entregasService.regresarDeposito(id);

    return ResponseEntity.status(HttpStatus.OK).body(entrega);
  }

  @SoloAdmin
  @PostMapping("/planificaciones")
  public ResponseEntity<PlanificacionAceptadaDto> planificarRutas() {
    this.entregasService.planificarRutasAsync();
    return ResponseEntity.status(HttpStatus.ACCEPTED)
        .body(new PlanificacionAceptadaDto(
            "Solicitud de planificación de rutas aceptada para procesamiento asíncrono",
            "ACEPTADA"));
  }
}
