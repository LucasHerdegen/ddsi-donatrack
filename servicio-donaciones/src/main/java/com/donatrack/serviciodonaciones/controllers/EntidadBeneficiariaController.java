package com.donatrack.serviciodonaciones.controllers;

import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.DonacionesAsignadasDto;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaDto;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaRequestDto;
import com.donatrack.serviciodonaciones.exceptions.UnauthorizedAccessException;
import com.donatrack.serviciodonaciones.security.JwtUser;
import com.donatrack.serviciodonaciones.security.JwtUserDto;
import com.donatrack.serviciodonaciones.security.RolesPermitidos;
import com.donatrack.serviciodonaciones.security.SoloAdmin;
import com.donatrack.serviciodonaciones.services.NecesidadMaterialService;
import com.donatrack.serviciodonaciones.services.implem.EntidadBeneficiariaService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/entidades-beneficiarias")
public class EntidadBeneficiariaController {

  private final EntidadBeneficiariaService service;
  private final NecesidadMaterialService necesidadMaterialService;

  @RolesPermitidos({"ENTIDAD_BENEFICIARIA", "ADMIN"})
  @PostMapping
  public ResponseEntity<EntidadBeneficiariaDto> crearEntidad(
      @JwtUser JwtUserDto user,
      @Valid @RequestBody EntidadBeneficiariaRequestDto dto) {
    String rol = normalizarRol(user);
    boolean esAdmin = esAdmin(rol);
    boolean esEntidad = "ENTIDAD_BENEFICIARIA".equals(rol);
    if (!esAdmin && !esEntidad) {
      throw new UnauthorizedAccessException(
          "No tenés permisos para registrar una entidad beneficiaria");
    }

    Long usuarioId = esEntidad && user != null ? user.getId() : null;
    EntidadBeneficiariaDto entidad = service.crear(dto, usuarioId);
    URI location = ServletUriComponentsBuilder
        .fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(entidad.getId())
        .toUri();
    return ResponseEntity.created(location).body(entidad);
  }

  @GetMapping("/{id}")
  public ResponseEntity<EntidadBeneficiariaDto> getEntidad(@PathVariable Long id) {
    return ResponseEntity.ok(service.getById(id));
  }

  @GetMapping("/usuario/{usuarioId}")
  public ResponseEntity<EntidadBeneficiariaDto> getEntidadPorUsuario(
      @PathVariable Long usuarioId) {
    return service.getByUsuarioId(usuarioId)
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.notFound().build());
  }

  @GetMapping
  public ResponseEntity<List<EntidadBeneficiariaDto>> getAll(
      @RequestParam(required = false) String razonSocial) {
    List<EntidadBeneficiariaDto> entidades = service.getAll(razonSocial);
    return ResponseEntity.ok(entidades);
  }

  @RolesPermitidos({"ENTIDAD_BENEFICIARIA", "ADMIN"})
  @PutMapping("/{id}")
  public ResponseEntity<EntidadBeneficiariaDto> update(
      @JwtUser JwtUserDto user,
      @PathVariable Long id,
      @Valid @RequestBody EntidadBeneficiariaRequestDto dto) {
    String rol = normalizarRol(user);
    boolean esAdmin = esAdmin(rol);
    boolean esEntidad = "ENTIDAD_BENEFICIARIA".equals(rol);
    if (!esAdmin && !esEntidad) {
      throw new UnauthorizedAccessException(
          "No tenés permisos para actualizar esta entidad beneficiaria");
    }
    if (esEntidad) {
      EntidadBeneficiariaDto existente = service.getById(id);
      Long usuarioPropietario = existente.getUsuarioId() != null
          ? existente.getUsuarioId()
          : existente.getId();
      if (user == null || user.getId() == null
          || !Objects.equals(usuarioPropietario, user.getId())) {
        throw new UnauthorizedAccessException(
            "Solo podés modificar los datos de tu propia organización");
      }
    }
    return ResponseEntity.ok(service.update(id, dto));
  }

  @SoloAdmin
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/{idEntidad}/donaciones")
  public ResponseEntity<List<DonacionesAsignadasDto>> getDonacionesAsignadas(
      @JwtUser JwtUserDto user,
      @PathVariable Long idEntidad,
      @RequestParam(required = false) Integer page,
      @RequestParam(required = false) Integer size) {
    necesidadMaterialService.validarAccesoEntidad(idEntidad, user);
    return ResponseEntity.ok(service.getDonacionesAsignadas(idEntidad, page, size));
  }

  private String normalizarRol(JwtUserDto user) {
    if (user == null || user.getRol() == null) {
      return "";
    }
    return user.getRol().trim().replaceFirst("^ROLE_", "").toUpperCase(Locale.ROOT);
  }

  private boolean esAdmin(String rolNormalizado) {
    return "ADMIN".equals(rolNormalizado) || "ADMINISTRADOR".equals(rolNormalizado);
  }
}
