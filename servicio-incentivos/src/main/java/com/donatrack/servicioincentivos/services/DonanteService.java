package com.donatrack.servicioincentivos.services;

import com.donatrack.servicioincentivos.domain.donante.CategoriaDonante;
import com.donatrack.servicioincentivos.dto.CategoriaDonanteResponse;
import com.donatrack.servicioincentivos.dto.DonacionResponse;
import com.donatrack.servicioincentivos.dto.DonanteParaRankingResponse;
import com.donatrack.servicioincentivos.dto.InsigniaResponse;
import com.donatrack.servicioincentivos.dto.InsigniaVisibilidadRequest;
import com.donatrack.servicioincentivos.dto.MetricasDonanteResponse;
import com.donatrack.servicioincentivos.dto.MisionResponse;
import com.donatrack.servicioincentivos.dto.UsuarioRegistradoEvento;
import java.util.List;

public interface DonanteService {
  void registrarDonante(UsuarioRegistradoEvento evento);

  void actualizarNombreDonante(Long id, String nombre);

  void actualizarVisibilidadInsignias(Long id, InsigniaVisibilidadRequest request);

  boolean getVisibilidadInsignias(Long id);

  List<CategoriaDonanteResponse> getCategoria(Long id);

  List<DonanteParaRankingResponse> getDonantesParaRanking(int anio, int mes);

  MetricasDonanteResponse getMetricas(Long id);

  List<DonacionResponse> getHistorial(Long id);

  MisionResponse getMision(Long id);

  List<InsigniaResponse> getInsignias(Long id);

  CategoriaDonante agregarCategoria(String nombre, Integer orden);
}
