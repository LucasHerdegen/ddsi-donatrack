package com.donatrack.serviciodonaciones.controllers;

import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialQueryDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialRequestDto;
import com.donatrack.serviciodonaciones.exceptions.UnauthorizedAccessException;
import com.donatrack.serviciodonaciones.security.JwtUser;
import com.donatrack.serviciodonaciones.security.JwtUserDto;
import com.donatrack.serviciodonaciones.services.NecesidadMaterialService;
import jakarta.validation.Valid;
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

import java.util.List;
import java.util.Locale;
import java.util.Set;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/entidades-beneficiarias")
public class NecesidadesMaterialesController {

    private static final Set<String> ROLES_ALTA_NECESIDAD = Set.of("ADMIN", "ADMINISTRADOR", "ENTIDAD_BENEFICIARIA");

    private final NecesidadMaterialService necesidadMaterialService;

    @PostMapping({"/{idEntidad}/necesidades/nueva", "/{idEntidad}/necesidades"})
    public ResponseEntity<NecesidadMaterialDto> registrarNecesidad(
            @JwtUser JwtUserDto user,
            @PathVariable Long idEntidad,
            @Valid @RequestBody NecesidadMaterialRequestDto dto
    ) {
        if (user == null || user.getRol() == null || !ROLES_ALTA_NECESIDAD.contains(user.getRol().toUpperCase(Locale.ROOT))) {
            throw new UnauthorizedAccessException("Sólo un administrador o una entidad beneficiaria puede registrar necesidades");
        }
        return ResponseEntity.ok(necesidadMaterialService.registrarNecesidad(idEntidad, dto));
    }

    @GetMapping("/{idEntidad}/necesidades")
    public ResponseEntity<List<NecesidadMaterialDto>> getNecesidadesPorEntidad(
            @PathVariable Long idEntidad,
            @ModelAttribute NecesidadMaterialQueryDto query
    ) {
        return ResponseEntity.ok(necesidadMaterialService.getNecesidadesPorEntidad(idEntidad, query));
    }

    @PatchMapping("/{idEntidad}/necesidades/{idNecesidad}/aumentar-cantidad")
    public ResponseEntity<Void> aumentarCantidad(
            @JwtUser JwtUserDto user,
            @PathVariable Long idEntidad,
            @PathVariable Long idNecesidad,
            @RequestBody java.util.Map<String, Integer> body
    ) {
        if (user == null || user.getRol() == null || !ROLES_ALTA_NECESIDAD.contains(user.getRol().toUpperCase(Locale.ROOT))) {
            throw new UnauthorizedAccessException("Sólo un administrador o una entidad beneficiaria puede modificar necesidades");
        }
        Integer nuevaCantidad = body.get("cantidadSolicitada");
        if (nuevaCantidad == null) {
            throw new IllegalArgumentException("El campo cantidadSolicitada es obligatorio");
        }
        necesidadMaterialService.aumentarCantidadNecesidad(idEntidad, idNecesidad, nuevaCantidad);
        return ResponseEntity.noContent().build();
    }
}
