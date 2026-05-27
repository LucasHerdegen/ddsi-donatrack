package com.donatrack.servicioincentivos.services;

import com.donatrack.servicioincentivos.dto.RankingResponse;
import com.donatrack.servicioincentivos.dto.Top3Request;
import com.donatrack.servicioincentivos.dto.Top3Response;

public interface RankingService {
  void guardarRanking(int anio, int mes, RankingResponse ranking);
  RankingResponse getRanking(int anio, int mes);
  void guardarTop3(Top3Request request);
  Top3Response getTop3(int anio, int mes);
}
