package com.donatrack.serviciodonaciones.services.implem;

import com.donatrack.serviciodonaciones.dtos.categorias.CategoriaDto;
import com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto;
import com.donatrack.serviciodonaciones.repositories.CategoriaRepository;
import com.donatrack.serviciodonaciones.repositories.SubcategoriaRepository;
import com.donatrack.serviciodonaciones.services.CategoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoriaServiceImplem implements CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final SubcategoriaRepository subcategoriaRepository;

    @Override
    public List<CategoriaDto> getCategorias() {
        return categoriaRepository.findAll().stream()
                .map(c -> new CategoriaDto(c.getId(), c.getNombre()))
                .collect(Collectors.toList());
    }

    @Override
    public List<SubcategoriaDto> getSubcategoriasByCategoriaId(Long categoriaId) {
        return subcategoriaRepository.findByCategoriaId(categoriaId).stream()
                .map(s -> new SubcategoriaDto(s.getId(), s.getNombre(), new CategoriaDto(s.getCategoria().getId(), s.getCategoria().getNombre())))
                .collect(Collectors.toList());
    }
}
