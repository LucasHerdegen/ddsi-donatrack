package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.vistas.CategoriaDonanteDto;
import com.donatrack.frontend.dto.vistas.InsigniaDto;
import com.donatrack.frontend.dto.vistas.MisionDto;
import java.util.List;

public interface IncentivosService {
  List<CategoriaDonanteDto> obtenerCategorias();
  List<MisionDto> obtenerMisiones();
  List<InsigniaDto> obtenerInsignias();
}
