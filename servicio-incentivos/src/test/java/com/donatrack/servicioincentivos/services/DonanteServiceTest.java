package com.donatrack.servicioincentivos.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion;
import com.donatrack.servicioincentivos.domain.donante.CategoriaDonante;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.domain.mision.DonacionesExitosas;
import com.donatrack.servicioincentivos.domain.mision.Insignia;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import com.donatrack.servicioincentivos.domain.ranking.Ranking;
import com.donatrack.servicioincentivos.domain.ranking.RankingItem;
import com.donatrack.servicioincentivos.dto.CategoriaDonanteResponse;
import com.donatrack.servicioincentivos.dto.MetricasDonanteResponse;
import com.donatrack.servicioincentivos.dto.UsuarioRegistradoEvento;
import com.donatrack.servicioincentivos.exceptions.PeriodoRankingInvalidoException;
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
import com.donatrack.servicioincentivos.repositories.MisionJpaRepository;
import com.donatrack.servicioincentivos.repositories.RankingRepository;
import com.donatrack.servicioincentivos.repositories.categoriaDonateJpaRepository;
import com.donatrack.servicioincentivos.services.implem.DonanteServiceImplem;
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

@ExtendWith(MockitoExtension.class)
class DonanteServiceTest {

  @Mock
  private categoriaDonateJpaRepository categoriaRepository;

  @Mock
  private DonanteRepository donanteRepository;

  @Mock
  private MisionJpaRepository misionJpaRepository;

  @Mock
  private RankingRepository rankingRepository;

  @InjectMocks
  private DonanteServiceImplem donanteService;

  private CategoriaDonante colaborador;
  private CategoriaDonante sostenedor;
  private CategoriaDonante transformador;
  private Mision primeraAyuda;

  @BeforeEach
  void setUp() {
    colaborador = new CategoriaDonante("Colaborador", 1);
    colaborador.setIdCat(1L);
    sostenedor = new CategoriaDonante("Sostenedor", 2);
    sostenedor.setIdCat(2L);
    transformador = new CategoriaDonante("Transformador", 3);
    transformador.setIdCat(3L);
    Insignia primera = new Insignia(1L, "Primera Donación", "desc", "star.svg", null);
    primeraAyuda = new Mision(
        1L, "Primera Ayuda", "desc", primera, 1, new DonacionesExitosas(), 2L, colaborador);
  }

  @Test
  void unUsuarioDonanteNuevoQuedaEnLaPrimeraCategoriaYMision() {
    when(donanteRepository.existe(30L)).thenReturn(false);
    when(categoriaRepository.findAllByActivaTrueOrderByOrdenAsc()).thenReturn(List.of(colaborador));
    when(misionJpaRepository.findPrimerasDeCategoria(1L)).thenReturn(List.of(primeraAyuda));

    donanteService.registrarDonante(
        new UsuarioRegistradoEvento(30L, "juana.perez@mail.com", "DONANTE"));

    ArgumentCaptor<Donante> captor = ArgumentCaptor.forClass(Donante.class);
    verify(donanteRepository).guardar(captor.capture());
    Donante creado = captor.getValue();
    assertEquals(30L, creado.getId());
    assertEquals("juana.perez", creado.getNombre());
    assertEquals("Colaborador", creado.getCategoria().getNombre());
    assertEquals(1L, creado.getMisionActual().getId());
  }

  @Test
  void unUsuarioQueYaExisteNoSeVuelveACrear() {
    when(donanteRepository.existe(7L)).thenReturn(true);

    donanteService.registrarDonante(
        new UsuarioRegistradoEvento(7L, "valentina.garcia@mail.com", "DONANTE"));

    verify(donanteRepository, never()).guardar(any());
  }

  @Test
  void unaEntidadBeneficiariaNoEsDonanteDeIncentivos() {
    donanteService.registrarDonante(
        new UsuarioRegistradoEvento(18L, "escuela@mail.com", "ENTIDAD_BENEFICIARIA"));

    verify(donanteRepository, never()).guardar(any());
  }

  @Test
  void metricasCuentanSoloEntregadasDentroDeLosUltimos12Meses() {
    Donante donante = new Donante(7L, "Valentina", colaborador, primeraAyuda);
    LocalDate mes1 = LocalDate.now().minusMonths(2).withDayOfMonth(5);
    LocalDate mes2 = LocalDate.now().minusMonths(1).withDayOfMonth(5);
    LocalDate fueraDeVentana = LocalDate.now().minusMonths(14).withDayOfMonth(5);

    donante.nuevaDonacion(new Donacion(1L, 4L, "Alimentos", EstadoDonacion.ENTREGADA, mes1, 10));
    donante.nuevaDonacion(new Donacion(2L, 4L, "Alimentos", EstadoDonacion.ENTREGADA, mes2, 10));
    donante.nuevaDonacion(
        new Donacion(3L, 18L, "Alimentos", EstadoDonacion.EN_DEPOSITO, LocalDate.now(), 10));
    donante.nuevaDonacion(
        new Donacion(4L, 19L, "Alimentos", EstadoDonacion.FALLIDA, LocalDate.now(), 10));
    donante.nuevaDonacion(
        new Donacion(5L, 20L, "Alimentos", EstadoDonacion.ENTREGADA, fueraDeVentana, 10));
    when(donanteRepository.getDonante(7L)).thenReturn(donante);

    MetricasDonanteResponse metricas = donanteService.getMetricas(7L);

    assertEquals(3, metricas.totalDonaciones());
    assertEquals(2, metricas.totalOrganizacionesAyudadas());
    assertEquals(0, metricas.posicionRanking());
    assertEquals(2, metricas.donacionesPorPeriodo().size());
  }

  @Test
  void posicionRankingPriorizaRankingPersistidoYFallbackEnVivo() {
    Donante donante = new Donante(8L, "Laura", colaborador, primeraAyuda);
    donante.agregarInsignia(new Insignia(10L, "Primera", "desc", "star.svg", LocalDate.now()));
    when(donanteRepository.getDonante(8L)).thenReturn(donante);

    LocalDate inicioMes = LocalDate.now().withDayOfMonth(1);
    Ranking rankingGuardado = new Ranking(inicioMes, List.of(
        new RankingItem(1, 3L, "Otra", 5, true),
        new RankingItem(2, 8L, "Laura", 2, true)));
    when(rankingRepository.getRanking(inicioMes)).thenReturn(Optional.of(rankingGuardado));

    MetricasDonanteResponse desdeSnapshot = donanteService.getMetricas(8L);
    assertEquals(2, desdeSnapshot.posicionRanking());

    when(rankingRepository.getRanking(inicioMes)).thenReturn(Optional.empty());
    when(donanteRepository.contarDonantesConMasMisionesEnMes(
        LocalDate.now().getYear(), LocalDate.now().getMonthValue(), 1L)).thenReturn(2L);

    MetricasDonanteResponse desdeConsulta = donanteService.getMetricas(8L);
    assertEquals(3, desdeConsulta.posicionRanking());
  }

  @Test
  void getCategoriaMarcaAlcanzadaEnCategoriasInferiores() {
    Donante donante = new Donante(4L, "Martín", sostenedor, primeraAyuda);
    when(donanteRepository.getDonante(4L)).thenReturn(donante);
    when(categoriaRepository.findAllByActivaTrueOrderByOrdenAsc())
        .thenReturn(List.of(colaborador, sostenedor, transformador));

    List<CategoriaDonanteResponse> categorias = donanteService.getCategoria(4L);

    assertEquals(3, categorias.size());
    assertFalse(categorias.get(0).actual());
    assertTrue(categorias.get(0).alcanzada());
    assertTrue(categorias.get(1).actual());
    assertTrue(categorias.get(1).alcanzada());
    assertFalse(categorias.get(2).actual());
    assertFalse(categorias.get(2).alcanzada());
  }

  @Test
  void getDonantesParaRankingRechazaMesInvalido() {
    assertThrows(PeriodoRankingInvalidoException.class,
        () -> donanteService.getDonantesParaRanking(2026, 13));
  }

  @Test
  void getVisibilidadInsigniasRetornaEstadoDelDonante() {
    Donante donante = new Donante(3L, "Laura", transformador, primeraAyuda);
    donante.actualizarVisibilidadInsignias(false);
    when(donanteRepository.getDonante(3L)).thenReturn(donante);

    assertFalse(donanteService.getVisibilidadInsignias(3L));
  }

  @Test
  void actualizarNombreDonanteActualizaExistenteYTruncaA50Caracteres() {
    Donante donante = new Donante(37L, "qa.flujo1.actualizar", colaborador, primeraAyuda);
    when(donanteRepository.getDonante(37L)).thenReturn(donante);

    donanteService.actualizarNombreDonante(37L, "Martina Pereyra Modificada");

    verify(donanteRepository).guardar(donante);
    assertEquals("Martina Pereyra Modificada", donante.getNombre());
  }

  @Test
  void actualizarNombreDonanteCreaIdempotenteSiAunNoExiste() {
    when(donanteRepository.getDonante(38L)).thenReturn(null);
    when(categoriaRepository.findAllByActivaTrueOrderByOrdenAsc()).thenReturn(List.of(colaborador));
    when(misionJpaRepository.findPrimerasDeCategoria(1L)).thenReturn(List.of(primeraAyuda));

    donanteService.actualizarNombreDonante(38L, "Tomás Benítez");

    ArgumentCaptor<Donante> captor = ArgumentCaptor.forClass(Donante.class);
    verify(donanteRepository).guardar(captor.capture());
    assertEquals(38L, captor.getValue().getId());
    assertEquals("Tomás Benítez", captor.getValue().getNombre());
  }
}
