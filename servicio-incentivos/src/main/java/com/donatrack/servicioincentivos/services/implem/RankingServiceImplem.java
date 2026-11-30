package com.donatrack.servicioincentivos.services.implem;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.domain.ranking.Ranking;
import com.donatrack.servicioincentivos.domain.ranking.RankingItem;
import com.donatrack.servicioincentivos.dto.DonanteRankingItemResponse;
import com.donatrack.servicioincentivos.dto.RankingExistentes;
import com.donatrack.servicioincentivos.dto.RankingQuery;
import com.donatrack.servicioincentivos.dto.RankingResponse;
import com.donatrack.servicioincentivos.dto.Top3Request;
import com.donatrack.servicioincentivos.dto.Top3Response;
import com.donatrack.servicioincentivos.exceptions.DonanteNotFoundException;
import com.donatrack.servicioincentivos.exceptions.PeriodoRankingInvalidoException;
import com.donatrack.servicioincentivos.exceptions.RankingNotFoundException;
import com.donatrack.servicioincentivos.exceptions.Top3NotFoundException;
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
import com.donatrack.servicioincentivos.repositories.RankingRepository;
import com.donatrack.servicioincentivos.services.RankingService;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RankingServiceImplem implements RankingService {

  private static final int TOP_PODIO = 3;

  private final RankingRepository rankingRepository;
  private final DonanteRepository donanteRepository;

  private LocalDate fechaDelPeriodo(int anio, int mes) {
    try {
      return LocalDate.of(anio, mes, 1);
    } catch (DateTimeException ex) {
      throw new PeriodoRankingInvalidoException(anio, mes, ex);
    }
  }

  @Override
  public void guardarRanking(int anio, int mes, RankingResponse request) {
    List<RankingItem> items = request.donantes().stream()
        .map(d -> aRankingItem(d, false))
        .toList();
    rankingRepository.guardarRanking(new Ranking(fechaDelPeriodo(anio, mes), items));
  }

  @Override
  @Transactional
  public RankingResponse calcularYGuardarRanking(int anio, int mes) {
    LocalDate fecha = fechaDelPeriodo(anio, mes);

    List<Donante> participantes = donanteRepository.getAllDonantes().stream()
        .filter(d -> d.cantidadMisionesCompletadasEn(anio, mes) > 0)
        .sorted(comparadorRankingDeterministico(anio, mes))
        .toList();

    List<RankingItem> items = new ArrayList<>();
    List<DonanteRankingItemResponse> respuestaItems = new ArrayList<>();

    for (int i = 0; i < participantes.size(); i++) {
      Donante donante = participantes.get(i);
      int posicion = i + 1;
      int misiones = donante.cantidadMisionesCompletadasEn(anio, mes);
      String nombre = donante.getNombre() != null
          ? donante.getNombre()
          : "Donante #" + donante.getId();
      boolean esTop3 = posicion <= TOP_PODIO;
      items.add(new RankingItem(posicion, donante.getId(), nombre, misiones, esTop3));
      respuestaItems.add(
          new DonanteRankingItemResponse(posicion, donante.getId(), nombre, misiones));
    }

    rankingRepository.guardarRanking(new Ranking(fecha, items));
    return new RankingResponse(anio, mes, respuestaItems);
  }

  private Comparator<Donante> comparadorRankingDeterministico(int anio, int mes) {
    return Comparator
        .comparingInt((Donante d) -> d.cantidadMisionesCompletadasEn(anio, mes))
        .reversed()
        .thenComparing(
            Comparator.comparingLong((Donante d) -> contarEntregadasEnMes(d, anio, mes)).reversed())
        .thenComparing(
            Comparator.comparingLong(this::contarTotalEntregadas).reversed())
        .thenComparing(Donante::getId, Comparator.nullsLast(Comparator.naturalOrder()));
  }

  private long contarEntregadasEnMes(Donante donante, int anio, int mes) {
    return donante.getHistorialDonaciones().stream()
        .filter(d -> d.getEstado() == EstadoDonacion.ENTREGADA
            && d.getFecha() != null
            && d.getFecha().getYear() == anio
            && d.getFecha().getMonthValue() == mes)
        .count();
  }

  private long contarTotalEntregadas(Donante donante) {
    return donante.getHistorialDonaciones().stream()
        .filter(d -> d.getEstado() == EstadoDonacion.ENTREGADA)
        .count();
  }

  @Override
  public RankingResponse getRanking(int anio, int mes) {
    Ranking ranking = rankingRepository.getRanking(fechaDelPeriodo(anio, mes))
        .orElseThrow(() -> new RankingNotFoundException(anio, mes));

    List<DonanteRankingItemResponse> donantes = (ranking.getItems() != null
        ? ranking.getItems() : List.<RankingItem>of())
        .stream()
        .sorted(Comparator.comparingInt(RankingItem::getPosicion))
        .map(i -> new DonanteRankingItemResponse(
            i.getPosicion(), i.getDonanteId(), i.getNombre(), i.getMisionesCompletadas()))
        .toList();

    return new RankingResponse(
        ranking.getFecha().getYear(), ranking.getFecha().getMonthValue(), donantes);
  }

  @Override
  public Page<DonanteRankingItemResponse> getRanking(int anio, int mes, RankingQuery query) {
    if (query == null) {
      query = new RankingQuery();
    }
    int pageNumber = query.getPage() != null && query.getPage() > 0 ? query.getPage() - 1 : 0;
    int pageSize = query.getSize() != null && query.getSize() > 0 ? query.getSize() : 10;
    Pageable pageable = PageRequest.of(pageNumber, pageSize);
    return getRanking(anio, mes, pageable);
  }

  @Override
  public Page<DonanteRankingItemResponse> getRanking(int anio, int mes, Pageable pageable) {
    Ranking ranking = rankingRepository.getRanking(fechaDelPeriodo(anio, mes))
        .orElseThrow(() -> new RankingNotFoundException(anio, mes));

    List<DonanteRankingItemResponse> donantes = (ranking.getItems() != null
        ? ranking.getItems() : List.<RankingItem>of())
        .stream()
        .sorted(Comparator.comparingInt(RankingItem::getPosicion))
        .map(i -> new DonanteRankingItemResponse(
            i.getPosicion(), i.getDonanteId(), i.getNombre(), i.getMisionesCompletadas()))
        .toList();

    if (pageable == null || pageable.isUnpaged()) {
      return new PageImpl<>(donantes, Pageable.unpaged(), donantes.size());
    }

    int start = (int) pageable.getOffset();
    if (start >= donantes.size()) {
      return new PageImpl<>(List.of(), pageable, donantes.size());
    }
    int end = Math.min((start + pageable.getPageSize()), donantes.size());
    List<DonanteRankingItemResponse> pagedDonantes = donantes.subList(start, end);

    return new PageImpl<>(pagedDonantes, pageable, donantes.size());
  }

  @Override
  public void guardarTop3(Top3Request request) {
    List<RankingItem> items = request.top3().stream()
        .map(d -> aRankingItem(d, true))
        .toList();
    rankingRepository.guardarTop3(fechaDelPeriodo(request.anio(), request.mes()), items);
  }

  @Override
  public Top3Response getTop3(int anio, int mes) {
    List<RankingItem> items = rankingRepository.getTop3(fechaDelPeriodo(anio, mes))
        .orElseThrow(() -> new Top3NotFoundException(anio, mes));

    List<DonanteRankingItemResponse> top3 = items.stream()
        .map(i -> new DonanteRankingItemResponse(
            i.getPosicion(), i.getDonanteId(), i.getNombre(), i.getMisionesCompletadas()))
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
    return new RankingItem(
        d.posicion(), d.donanteId(), d.nombre(), d.misionesCompletadas(), esTop3);
  }
}
