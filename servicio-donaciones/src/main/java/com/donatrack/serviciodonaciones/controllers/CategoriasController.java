package com.donatrack.serviciodonaciones.controllers;

import com.donatrack.serviciodonaciones.dtos.categorias.CategoriaDto;
import com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto;
import com.donatrack.serviciodonaciones.services.CategoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/categorias")
public class CategoriasController {

    private final CategoriaService categoriaService;

    @GetMapping
    public ResponseEntity<List<CategoriaDto>> getCategorias() {
        return ResponseEntity.ok(categoriaService.getCategorias());
    }

    @GetMapping("/{id}/subcategorias")
    public ResponseEntity<List<SubcategoriaDto>> getSubcategorias(@PathVariable Long id) {
        return ResponseEntity.ok(categoriaService.getSubcategoriasByCategoriaId(id));
    }

    @GetMapping("/subcategorias")
    public ResponseEntity<List<SubcategoriaDto>> getTodasLasSubcategorias() {
        return ResponseEntity.ok(categoriaService.getTodasLasSubcategorias());
    }
}
