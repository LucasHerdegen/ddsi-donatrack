package com.donatrack.servicioincentivos.services;

import com.donatrack.servicioincentivos.dto.InsigniaVisibilidadRequest;

public interface DonanteService {
  void actualizarVisibilidadInsignias(Long id, InsigniaVisibilidadRequest request);
}
