package com.donatrack.serviciodonaciones.controllers;

import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialQueryDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialRequestDto;
import com.donatrack.serviciodonaciones.exceptions.UnauthorizedAccessException;
import com.donatrack.serviciodonaciones.security.JwtUser;
import com.donatrack.serviciodonaciones.security.JwtUserDto;
import com.donatrack.serviciodonaciones.security.RolesPermitidos;
import com.donatrack.serviciodonaciones.services.NecesidadMaterialService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/entidades-beneficiarias")
public class NecesidadesMaterialesController {

  private static final Set<String> ROLES_ALTA_NECESIDAD =
      Set.of("ADMIN", "ADMINISTRADOR", "ENTIDAD_BENEFICIARIA");

  private final NecesidadMaterialService necesidadMaterialService;
  private final Validator validator;

  @RolesPermitidos({"ENTIDAD_BENEFICIARIA", "ADMIN"})
  @PostMapping({"/{idEntidad}/necesidades/nueva", "/{idEntidad}/necesidades"})
  public ResponseEntity<NecesidadMaterialDto> registrarNecesidad(
      @JwtUser JwtUserDto user,
      @PathVariable Long idEntidad,
      @RequestBody(required = false) NecesidadMaterialRequestDto dto) {
    if (!tieneRolAutorizado(user)) {
      throw new UnauthorizedAccessException(
          "Sólo un administrador o una entidad beneficiaria puede registrar necesidades");
    }
    necesidadMaterialService.validarAccesoEntidad(idEntidad, user);
    validarSolicitud(dto);
    return ResponseEntity.ok(necesidadMaterialService.registrarNecesidad(idEntidad, dto));
  }

  @GetMapping("/{idEntidad}/necesidades")
  public ResponseEntity<List<NecesidadMaterialDto>> getNecesidadesPorEntidad(
      @PathVariable Long idEntidad,
      @ModelAttribute NecesidadMaterialQueryDto query) {
    return ResponseEntity.ok(necesidadMaterialService.getNecesidadesPorEntidad(idEntidad, query));
  }

  @RolesPermitidos({"ENTIDAD_BENEFICIARIA", "ADMIN"})
  @PatchMapping("/{idEntidad}/necesidades/{idNecesidad}/aumentar-cantidad")
  public ResponseEntity<Void> aumentarCantidad(
      @JwtUser JwtUserDto user,
      @PathVariable Long idEntidad,
      @PathVariable Long idNecesidad,
      @RequestBody Map<String, Integer> body) {
    if (!tieneRolAutorizado(user)) {
      throw new UnauthorizedAccessException(
          "Sólo un administrador o una entidad beneficiaria puede modificar necesidades");
    }
    necesidadMaterialService.validarAccesoEntidad(idEntidad, user);
    Integer nuevaCantidad = body.get("cantidadSolicitada");
    if (nuevaCantidad == null) {
      throw new IllegalArgumentException("El campo cantidadSolicitada es obligatorio");
    }
    necesidadMaterialService.aumentarCantidadNecesidad(idEntidad, idNecesidad, nuevaCantidad);
    return ResponseEntity.noContent().build();
  }

  private void validarSolicitud(NecesidadMaterialRequestDto dto) {
    if (dto == null) {
      throw new IllegalArgumentException("El cuerpo de la solicitud es obligatorio");
    }
    Set<ConstraintViolation<NecesidadMaterialRequestDto>> violations = validator.validate(dto);
    if (!violations.isEmpty()) {
      throw new ConstraintViolationException(violations);
    }
  }

  private boolean tieneRolAutorizado(JwtUserDto user) {
    if (user == null || user.getRol() == null) {
      return false;
    }
    String rolNormalizado =
        user.getRol().trim().replaceFirst("^ROLE_", "").toUpperCase(Locale.ROOT);
    return ROLES_ALTA_NECESIDAD.contains(rolNormalizado);
  }
}
