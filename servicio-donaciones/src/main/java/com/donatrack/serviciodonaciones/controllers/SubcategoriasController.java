package com.donatrack.serviciodonaciones.controllers;

import com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto;
import com.donatrack.serviciodonaciones.services.CategoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/subcategorias")
public class SubcategoriasController {

    private final CategoriaService categoriaService;

    @GetMapping
    public ResponseEntity<List<SubcategoriaDto>> getSubcategorias() {
        return ResponseEntity.ok(categoriaService.getTodasLasSubcategorias());
    }
}
