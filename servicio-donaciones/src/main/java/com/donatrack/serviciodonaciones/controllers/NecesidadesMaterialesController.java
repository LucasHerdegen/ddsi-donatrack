package com.donatrack.serviciodonaciones.controllers;

import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialQueryDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialRequestDto;
import com.donatrack.serviciodonaciones.services.NecesidadMaterialService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/entidades-beneficiarias")
public class NecesidadesMaterialesController {

    private final NecesidadMaterialService necesidadMaterialService;

    @PostMapping({"/{idEntidad}/necesidades/nueva", "/{idEntidad}/necesidades"})
    public ResponseEntity<NecesidadMaterialDto> registrarNecesidad(
            @PathVariable Long idEntidad,
            @Valid @RequestBody NecesidadMaterialRequestDto dto
    ) {
        return ResponseEntity.ok(necesidadMaterialService.registrarNecesidad(idEntidad, dto));
    }

    @GetMapping("/{idEntidad}/necesidades")
    public ResponseEntity<List<NecesidadMaterialDto>> getNecesidadesPorEntidad(
            @PathVariable Long idEntidad,
            @ModelAttribute NecesidadMaterialQueryDto query
    ) {
        return ResponseEntity.ok(necesidadMaterialService.getNecesidadesPorEntidad(idEntidad, query));
    }
}
