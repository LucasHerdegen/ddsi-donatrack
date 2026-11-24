package com.donatrack.servicioincentivos.services;

import com.donatrack.servicioincentivos.dto.DonanteRankingItemResponse;
import com.donatrack.servicioincentivos.dto.RankingExistentes;
import com.donatrack.servicioincentivos.dto.RankingQuery;
import com.donatrack.servicioincentivos.dto.RankingResponse;
import com.donatrack.servicioincentivos.dto.Top3Request;
import com.donatrack.servicioincentivos.dto.Top3Response;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RankingService {
  void guardarRanking(int anio, int mes, RankingResponse ranking);

  RankingResponse calcularYGuardarRanking(int anio, int mes);

  RankingResponse getRanking(int anio, int mes);

  Page<DonanteRankingItemResponse> getRanking(int anio, int mes, RankingQuery query);

  Page<DonanteRankingItemResponse> getRanking(int anio, int mes, Pageable pageable);

  void guardarTop3(Top3Request request);

  Top3Response getTop3(int anio, int mes);

  List<RankingExistentes> getExistentes();
}
