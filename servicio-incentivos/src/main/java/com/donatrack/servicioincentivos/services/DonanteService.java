package com.donatrack.servicioincentivos.services;

import com.donatrack.servicioincentivos.dto.CategoriaDonanteResponse;
import com.donatrack.servicioincentivos.dto.InsigniaVisibilidadRequest;

public interface DonanteService {
  void actualizarVisibilidadInsignias(Long id, InsigniaVisibilidadRequest request);

  CategoriaDonanteResponse getCategoria(Long id);
}
