package com.donatrack.servicioincentivos.services.implem;

import com.donatrack.servicioincentivos.domain.ranking.Ranking;
import com.donatrack.servicioincentivos.domain.ranking.RankingItem;
import com.donatrack.servicioincentivos.dto.DonanteRankingItemResponse;
import com.donatrack.servicioincentivos.dto.RankingResponse;
import com.donatrack.servicioincentivos.dto.Top3Request;
import com.donatrack.servicioincentivos.dto.Top3Response;
import com.donatrack.servicioincentivos.exceptions.RankingNotFoundException;
import com.donatrack.servicioincentivos.exceptions.Top3NotFoundException;
import com.donatrack.servicioincentivos.repositories.RankingRepository;
import com.donatrack.servicioincentivos.services.RankingService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RankingServiceImplem implements RankingService {

  private final RankingRepository rankingRepository;

  @Override
  public void guardarRanking(int anio, int mes, RankingResponse request) {
    List<RankingItem> items = request.donantes().stream()
        .map(d -> new RankingItem(d.posicion(), d.donanteId(), d.nombre(), d.misionesCompletadas()))
        .toList();
    rankingRepository.guardarRanking(new Ranking(anio, mes, items));
  }

  @Override
  public RankingResponse getRanking(int anio, int mes) {
    Ranking ranking = rankingRepository.getRanking(anio, mes)
        .orElseThrow(() -> new RankingNotFoundException(anio, mes));

    List<DonanteRankingItemResponse> donantes = ranking.getItems().stream()
        .map(i -> new DonanteRankingItemResponse(i.getPosicion(), i.getDonanteId(), i.getNombre(), i.getMisionesCompletadas()))
        .toList();

    return new RankingResponse(ranking.getAnio(), ranking.getMes(), donantes);
  }

  @Override
  public void guardarTop3(Top3Request request) {
    List<RankingItem> items = request.top3().stream()
        .map(d -> new RankingItem(d.posicion(), d.donanteId(), d.nombre(), d.misionesCompletadas()))
        .toList();
    rankingRepository.guardarTop3(request.anio(), request.mes(), items);
  }

  @Override
  public Top3Response getTop3(int anio, int mes) {
    List<RankingItem> items = rankingRepository.getTop3(anio, mes)
        .orElseThrow(() -> new Top3NotFoundException(anio, mes));

    List<DonanteRankingItemResponse> top3 = items.stream()
        .map(i -> new DonanteRankingItemResponse(i.getPosicion(), i.getDonanteId(), i.getNombre(), i.getMisionesCompletadas()))
        .toList();

    return new Top3Response(anio, mes, top3);
  }
}
