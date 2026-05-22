package com.donatrack.servicioincentivos.services;

import com.donatrack.servicioincentivos.dto.CategoriaDonanteResponse;
import com.donatrack.servicioincentivos.dto.DonanteParaRankingResponse;
import com.donatrack.servicioincentivos.dto.InsigniaVisibilidadRequest;
import java.util.List;

public interface DonanteService {
  void actualizarVisibilidadInsignias(Long id, InsigniaVisibilidadRequest request);

  CategoriaDonanteResponse getCategoria(Long id);

  List<DonanteParaRankingResponse> getDonantesParaRanking();
}
