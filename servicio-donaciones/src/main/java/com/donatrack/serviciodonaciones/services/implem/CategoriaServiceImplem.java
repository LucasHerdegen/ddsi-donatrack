package com.donatrack.serviciodonaciones.services.implem;

import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.dtos.categorias.CategoriaDto;
import com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto;
import com.donatrack.serviciodonaciones.repositories.CategoriaRepository;
import com.donatrack.serviciodonaciones.repositories.SubcategoriaRepository;
import com.donatrack.serviciodonaciones.services.CategoriaService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoriaServiceImplem implements CategoriaService {

  private final CategoriaRepository categoriaRepository;
  private final SubcategoriaRepository subcategoriaRepository;

  @Override
  public List<CategoriaDto> getCategorias() {
    return categoriaRepository.findAll().stream()
        .map(c -> new CategoriaDto(c.getId(), c.getNombre()))
        .toList();
  }

  @Override
  public List<SubcategoriaDto> getSubcategoriasByCategoriaId(Long categoriaId) {
    return subcategoriaRepository.findByCategoriaId(categoriaId).stream()
        .map(this::toDto)
        .toList();
  }

  @Override
  public List<SubcategoriaDto> getTodasLasSubcategorias() {
    return subcategoriaRepository.findAllWithCategoria().stream()
        .map(this::toDto)
        .toList();
  }

  private SubcategoriaDto toDto(Subcategoria subcategoria) {
    CategoriaDto categoriaDto = subcategoria.getCategoria() != null
        ? new CategoriaDto(
            subcategoria.getCategoria().getId(),
            subcategoria.getCategoria().getNombre())
        : null;
    return new SubcategoriaDto(
        subcategoria.getId(),
        subcategoria.getNombre(),
        categoriaDto,
        subcategoria.getUnidadMedida());
  }
}
