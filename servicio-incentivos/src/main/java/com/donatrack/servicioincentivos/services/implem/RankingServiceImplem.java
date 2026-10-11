package com.donatrack.servicioincentivos.services.implem;

import com.donatrack.servicioincentivos.domain.ranking.Ranking;
import com.donatrack.servicioincentivos.domain.ranking.RankingItem;
import com.donatrack.servicioincentivos.dto.DonanteRankingItemResponse;
import com.donatrack.servicioincentivos.dto.RankingExistentes;
import com.donatrack.servicioincentivos.dto.RankingResponse;
import com.donatrack.servicioincentivos.dto.Top3Request;
import com.donatrack.servicioincentivos.dto.Top3Response;
import com.donatrack.servicioincentivos.exceptions.DonanteNotFoundException;
import com.donatrack.servicioincentivos.exceptions.RankingNotFoundException;
import com.donatrack.servicioincentivos.exceptions.Top3NotFoundException;
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
import com.donatrack.servicioincentivos.repositories.RankingRepository;
import com.donatrack.servicioincentivos.services.RankingService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RankingServiceImplem implements RankingService {

  private final RankingRepository rankingRepository;
  private final DonanteRepository donanteRepository;

  @Override
  public void guardarRanking(int anio, int mes, RankingResponse request) {
    List<RankingItem> items = request.donantes().stream()
        .map(d -> aRankingItem(d, false))
        .toList();
    rankingRepository.guardarRanking(new Ranking(LocalDate.of(anio, mes, 1), items));
  }

  @Override
  public RankingResponse getRanking(int anio, int mes) {
    Ranking ranking = rankingRepository.getRanking(LocalDate.of(anio, mes, 1))
        .orElseThrow(() -> new RankingNotFoundException(anio, mes));

    List<DonanteRankingItemResponse> donantes = ranking.getItems().stream()
        .map(i -> new DonanteRankingItemResponse(i.getPosicion(), i.getDonanteId(), i.getNombre(), i.getMisionesCompletadas()))
        .toList();

    return new RankingResponse(ranking.getFecha().getYear(), ranking.getFecha().getMonthValue(), donantes);
  }

  @Override
  public void guardarTop3(Top3Request request) {
    List<RankingItem> items = request.top3().stream()
        .map(d -> aRankingItem(d, true))
        .toList();
    rankingRepository.guardarTop3(LocalDate.of(request.anio(), request.mes(), 1), items);
  }

  @Override
  public Top3Response getTop3(int anio, int mes) {
    List<RankingItem> items = rankingRepository.getTop3(LocalDate.of(anio, mes, 1))
        .orElseThrow(() -> new Top3NotFoundException(anio, mes));

    List<DonanteRankingItemResponse> top3 = items.stream()
        .map(i -> new DonanteRankingItemResponse(i.getPosicion(), i.getDonanteId(), i.getNombre(), i.getMisionesCompletadas()))
        .toList();

    return new Top3Response(anio, mes, top3);
  }

  @Override
  public List<RankingExistentes> getExistentes() {
    return rankingRepository.getExistentes();
  }

  private RankingItem aRankingItem(DonanteRankingItemResponse d, boolean esTop3) {
    if (donanteRepository.getDonante(d.donanteId()) == null) {
      throw new DonanteNotFoundException(d.donanteId());
    }
    return new RankingItem(d.posicion(), d.donanteId(), d.nombre(), d.misionesCompletadas(), esTop3);
  }
}
