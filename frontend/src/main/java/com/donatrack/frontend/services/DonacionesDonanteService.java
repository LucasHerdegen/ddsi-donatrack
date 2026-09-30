package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.vistas.CategoriaDto;
import com.donatrack.frontend.dto.vistas.DonacionFiltroDto;
import com.donatrack.frontend.dto.vistas.EstadoDto;
import com.donatrack.frontend.dto.vistas.SubcategoriaDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DonacionesDonanteService {

  public List<EstadoDto> obtenerEstados() {
    return DatosDeEjemplo.estados();
  }

  public List<CategoriaDto> obtenerCategorias() {
    return DatosDeEjemplo.categorias();
  }

  public List<SubcategoriaDto> obtenerSubcategorias(Long categoriaId) {
    return DatosDeEjemplo.subcategorias().stream()
        .filter(sub -> sub.categoriaId().equals(categoriaId))
        .toList();
  }

  public List<DonacionFiltroDto> obtenerDonacionesFiltradas(Long estadoId, Long categoriaId, List<Long> subcategoriaIds) {
    return DatosDeEjemplo.donacionesEnCurso().stream()
        .filter(d -> estadoId == null || d.estado().id().equals(estadoId))
        .toList();
  }
}
