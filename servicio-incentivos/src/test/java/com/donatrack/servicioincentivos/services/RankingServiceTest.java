package com.donatrack.servicioincentivos.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion;
import com.donatrack.servicioincentivos.domain.donante.CategoriaDonante;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.domain.mision.Insignia;
import com.donatrack.servicioincentivos.domain.ranking.Ranking;
import com.donatrack.servicioincentivos.domain.ranking.RankingItem;
import com.donatrack.servicioincentivos.dto.DonanteRankingItemResponse;
import com.donatrack.servicioincentivos.dto.RankingQuery;
import com.donatrack.servicioincentivos.dto.RankingResponse;
import com.donatrack.servicioincentivos.exceptions.PeriodoRankingInvalidoException;
import com.donatrack.servicioincentivos.exceptions.RankingNotFoundException;
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
import com.donatrack.servicioincentivos.repositories.RankingRepository;
import com.donatrack.servicioincentivos.services.implem.RankingServiceImplem;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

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

  @Test
  void calcularYGuardarRankingOrdenaYMarcaTop3Deterministico() {
    CategoriaDonante cat = new CategoriaDonante("Colaborador", 1);
    LocalDate fechaNov = LocalDate.of(2026, 11, 5);

    Donante laura = new Donante(3L, "Laura Gómez", cat, null);
    laura.agregarInsignia(new Insignia(1L, "I1", "d", "f", fechaNov));
    laura.agregarInsignia(new Insignia(2L, "I2", "d", "f", fechaNov));

    Donante sofia = new Donante(5L, "Sofía López", cat, null);
    sofia.agregarInsignia(new Insignia(3L, "I1", "d", "f", fechaNov));
    sofia.nuevaDonacion(new Donacion(1L, 17L, "Alimentos", EstadoDonacion.ENTREGADA, fechaNov, 5));

    Donante tech = new Donante(13L, "TechCorp", cat, null);
    tech.agregarInsignia(new Insignia(4L, "I1", "d", "f", fechaNov));

    Donante martin = new Donante(4L, "Martín", cat, null);
    martin.agregarInsignia(new Insignia(5L, "I1", "d", "f", fechaNov));

    Donante sinMisiones = new Donante(8L, "Diego", cat, null);

    when(donanteRepository.getAllDonantes())
        .thenReturn(List.of(martin, sinMisiones, tech, sofia, laura));

    RankingResponse resultado = rankingService.calcularYGuardarRanking(2026, 11);

    assertEquals(4, resultado.donantes().size());
    assertEquals("Laura Gómez", resultado.donantes().get(0).nombre());
    assertEquals("Sofía López", resultado.donantes().get(1).nombre());
    assertEquals("Martín", resultado.donantes().get(2).nombre());
    assertEquals("TechCorp", resultado.donantes().get(3).nombre());

    ArgumentCaptor<Ranking> captor = ArgumentCaptor.forClass(Ranking.class);
    verify(rankingRepository).guardarRanking(captor.capture());
    List<RankingItem> guardados = captor.getValue().getItems();
    assertEquals(LocalDate.of(2026, 11, 1), captor.getValue().getFecha());
    assertEquals(3, guardados.stream().filter(RankingItem::isEsTop3).count());
    assertTrue(guardados.get(2).isEsTop3());
  }

  @Test
  void calcularYGuardarRankingRechazaMesInvalido() {
    assertThrows(PeriodoRankingInvalidoException.class,
        () -> rankingService.calcularYGuardarRanking(2026, 13));
  }
}
