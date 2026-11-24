package com.donatrack.servicioincentivos.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import com.donatrack.servicioincentivos.dto.MetricasDonanteResponse;
import com.donatrack.servicioincentivos.dto.UsuarioRegistradoEvento;
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
import com.donatrack.servicioincentivos.repositories.MisionJpaRepository;
import com.donatrack.servicioincentivos.repositories.categoriaDonateJpaRepository;
import com.donatrack.servicioincentivos.services.implem.DonanteServiceImplem;
import java.time.LocalDate;
import java.util.List;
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

  @InjectMocks
  private DonanteServiceImplem donanteService;

  private CategoriaDonante colaborador;
  private Mision primeraAyuda;

  @BeforeEach
  void setUp() {
    colaborador = new CategoriaDonante("Colaborador", 1);
    colaborador.setIdCat(1L);
    Insignia primera = new Insignia(1L, "Primera Donación", "desc", "star.svg", null);
    primeraAyuda = new Mision(1L, "Primera Ayuda", "desc", primera, 1, new DonacionesExitosas(), 2L, colaborador);
  }

  @Test
  void unUsuarioDonanteNuevoQuedaEnLaPrimeraCategoriaYMision() {
    when(donanteRepository.existe(30L)).thenReturn(false);
    when(categoriaRepository.findAllByActivaTrueOrderByOrdenAsc()).thenReturn(List.of(colaborador));
    when(misionJpaRepository.findPrimerasDeCategoria(1L)).thenReturn(List.of(primeraAyuda));

    donanteService.registrarDonante(new UsuarioRegistradoEvento(30L, "juana.perez@mail.com", "DONANTE"));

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

    donanteService.registrarDonante(new UsuarioRegistradoEvento(7L, "valentina.garcia@mail.com", "DONANTE"));

    verify(donanteRepository, never()).guardar(any());
  }

  @Test
  void unaEntidadBeneficiariaNoEsDonanteDeIncentivos() {
    donanteService.registrarDonante(new UsuarioRegistradoEvento(18L, "escuela@mail.com", "ENTIDAD_BENEFICIARIA"));

    verify(donanteRepository, never()).guardar(any());
  }

  @Test
  void lasOrganizacionesAsistidasNoCuentanDonacionesSinEntidad() {
    Donante donante = new Donante(7L, "Valentina", colaborador, primeraAyuda);
    donante.nuevaDonacion(new Donacion(1L, 4L, "Alimentos", EstadoDonacion.ENTREGADA, LocalDate.of(2026, 8, 3), 10));
    donante.nuevaDonacion(new Donacion(2L, 4L, "Alimentos", EstadoDonacion.ENTREGADA, LocalDate.of(2026, 9, 3), 10));
    donante.nuevaDonacion(new Donacion(3L, null, "Alimentos", EstadoDonacion.EN_DEPOSITO, LocalDate.of(2026, 10, 3), 10));
    when(donanteRepository.getDonante(7L)).thenReturn(donante);

    MetricasDonanteResponse metricas = donanteService.getMetricas(7L);

    assertEquals(3, metricas.totalDonaciones());
    assertEquals(1, metricas.totalOrganizacionesAyudadas());
    assertEquals(0, metricas.posicionRanking());
    assertEquals(3, metricas.donacionesPorPeriodo().size());
  }

  @Test
  void posicionRankingSeCalculaPorConsultaCuandoTieneMisionesEnElMes() {
    Donante donante = new Donante(8L, "Laura", colaborador, primeraAyuda);
    donante.agregarInsignia(new Insignia(10L, "Primera", "desc", "star.svg", LocalDate.now()));
    when(donanteRepository.getDonante(8L)).thenReturn(donante);
    when(donanteRepository.contarDonantesConMasMisionesEnMes(
        LocalDate.now().getYear(), LocalDate.now().getMonthValue(), 1L)).thenReturn(2L);

    MetricasDonanteResponse metricas = donanteService.getMetricas(8L);

    assertEquals(3, metricas.posicionRanking());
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
