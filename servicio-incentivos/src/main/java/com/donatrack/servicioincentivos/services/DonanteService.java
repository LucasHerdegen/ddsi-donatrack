package com.donatrack.servicioincentivos.services;

import com.donatrack.servicioincentivos.dto.CategoriaDonanteResponse;
import com.donatrack.servicioincentivos.dto.DonacionEntregadaRequest;
import com.donatrack.servicioincentivos.dto.DonacionEventoRequest;
import com.donatrack.servicioincentivos.dto.DonacionResponse;
import com.donatrack.servicioincentivos.dto.DonanteParaRankingResponse;
import com.donatrack.servicioincentivos.dto.InsigniaResponse;
import com.donatrack.servicioincentivos.dto.InsigniaVisibilidadRequest;
import com.donatrack.servicioincentivos.dto.MetricasDonanteResponse;
import com.donatrack.servicioincentivos.dto.MisionResponse;
import java.util.List;

public interface DonanteService {
  DonacionResponse procesarEventoDonacion(DonacionEventoRequest request);

  void procesarDonacionEntregada(Long donacionId, DonacionEntregadaRequest request);

  void actualizarVisibilidadInsignias(Long id, InsigniaVisibilidadRequest request);

  CategoriaDonanteResponse getCategoria(Long id);

  List<DonanteParaRankingResponse> getDonantesParaRanking(int anio, int mes);

  MetricasDonanteResponse getMetricas(Long id);

  List<DonacionResponse> getHistorial(Long id);

  MisionResponse getMision(Long id);

  List<InsigniaResponse> getInsignias(Long id);
}
