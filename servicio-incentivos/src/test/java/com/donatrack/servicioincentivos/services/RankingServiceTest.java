package com.donatrack.servicioincentivos.services;

import com.donatrack.servicioincentivos.domain.ranking.Ranking;
import com.donatrack.servicioincentivos.domain.ranking.RankingItem;
import com.donatrack.servicioincentivos.dto.DonanteRankingItemResponse;
import com.donatrack.servicioincentivos.dto.RankingQuery;
import com.donatrack.servicioincentivos.exceptions.RankingNotFoundException;
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
import com.donatrack.servicioincentivos.repositories.RankingRepository;
import com.donatrack.servicioincentivos.services.implem.RankingServiceImplem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RankingServiceTest {

  @Mock
  private RankingRepository rankingRepository;

  @Mock
  private DonanteRepository donanteRepository;

  @InjectMocks
  private RankingServiceImplem rankingService;

  private Ranking ranking;

  @BeforeEach
  void setUp() {
    List<RankingItem> items = List.of(
        new RankingItem(1, 101L, "Donante 1", 10, true),
        new RankingItem(2, 102L, "Donante 2", 8, true),
        new RankingItem(3, 103L, "Donante 3", 6, true),
        new RankingItem(4, 104L, "Donante 4", 4, false),
        new RankingItem(5, 105L, "Donante 5", 2, false)
    );
    ranking = new Ranking(LocalDate.of(2024, 5, 1), items);
  }

  @Test
  void getRankingPaginado_primeraPagina() {
    when(rankingRepository.getRanking(LocalDate.of(2024, 5, 1))).thenReturn(Optional.of(ranking));

    Page<DonanteRankingItemResponse> page = rankingService.getRanking(2024, 5, PageRequest.of(0, 2));

    assertNotNull(page);
    assertEquals(2, page.getContent().size());
    assertEquals(5, page.getTotalElements());
    assertEquals(3, page.getTotalPages());
    assertEquals("Donante 1", page.getContent().get(0).nombre());
    assertEquals("Donante 2", page.getContent().get(1).nombre());
  }

  @Test
  void getRankingPaginado_segundaPagina() {
    when(rankingRepository.getRanking(LocalDate.of(2024, 5, 1))).thenReturn(Optional.of(ranking));

    Page<DonanteRankingItemResponse> page = rankingService.getRanking(2024, 5, PageRequest.of(1, 2));

    assertNotNull(page);
    assertEquals(2, page.getContent().size());
    assertEquals(5, page.getTotalElements());
    assertEquals("Donante 3", page.getContent().get(0).nombre());
    assertEquals("Donante 4", page.getContent().get(1).nombre());
  }

  @Test
  void getRankingPaginado_paginaFueraDeRangoRetornaVacio() {
    when(rankingRepository.getRanking(LocalDate.of(2024, 5, 1))).thenReturn(Optional.of(ranking));

    Page<DonanteRankingItemResponse> page = rankingService.getRanking(2024, 5, PageRequest.of(10, 2));

    assertNotNull(page);
    assertTrue(page.getContent().isEmpty());
    assertEquals(5, page.getTotalElements());
  }

  @Test
  void getRankingPaginado_noExisteLanzaExcepcion() {
    when(rankingRepository.getRanking(LocalDate.of(2024, 5, 1))).thenReturn(Optional.empty());

    assertThrows(RankingNotFoundException.class, () ->
        rankingService.getRanking(2024, 5, PageRequest.of(0, 10))
    );
  }

  @Test
  void getRankingPaginado_conRankingQuery() {
    when(rankingRepository.getRanking(LocalDate.of(2024, 5, 1))).thenReturn(Optional.of(ranking));

    RankingQuery query = RankingQuery.builder().page(1).size(2).build();
    Page<DonanteRankingItemResponse> page = rankingService.getRanking(2024, 5, query);

    assertNotNull(page);
    assertEquals(2, page.getContent().size());
    assertEquals(5, page.getTotalElements());
    assertEquals("Donante 1", page.getContent().get(0).nombre());
    assertEquals("Donante 2", page.getContent().get(1).nombre());
  }

  @Test
  void getRankingPaginado_conRankingQuerySegundaPagina() {
    when(rankingRepository.getRanking(LocalDate.of(2024, 5, 1))).thenReturn(Optional.of(ranking));

    RankingQuery query = RankingQuery.builder().page(2).size(2).build();
    Page<DonanteRankingItemResponse> page = rankingService.getRanking(2024, 5, query);

    assertNotNull(page);
    assertEquals(2, page.getContent().size());
    assertEquals(5, page.getTotalElements());
    assertEquals("Donante 3", page.getContent().get(0).nombre());
    assertEquals("Donante 4", page.getContent().get(1).nombre());
  }

  @Test
  void getRankingPaginado_pageableNuloRetornaTodos() {
    when(rankingRepository.getRanking(LocalDate.of(2024, 5, 1))).thenReturn(Optional.of(ranking));

    Page<DonanteRankingItemResponse> page = rankingService.getRanking(2024, 5, (Pageable) null);

    assertNotNull(page);
    assertEquals(5, page.getContent().size());
    assertEquals(5, page.getTotalElements());
  }
}
