package com.donatrack.serviciodonaciones.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.serviciodonaciones.batch.AsignacionDonacionesJob;
import com.donatrack.serviciodonaciones.batch.BatchJobResult;
import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.AsignadorDonaciones;
import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.RankingNecesidades;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import com.donatrack.serviciodonaciones.repositories.DonacionSegmentadaRepository;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import com.donatrack.serviciodonaciones.repositories.RankingNecesidadesRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AsignacionDonacionesJobTest {

  @Mock
  private AsignadorDonaciones asignador;

  @Mock
  private DonacionSegmentadaRepository donacionRepo;

  @Mock
  private EntidadBeneficiariaRepository entidadRepo;

  @Mock
  private RankingNecesidadesRepository rankingNecesidadesRepository;

  @InjectMocks
  private AsignacionDonacionesJob asignacionJob;

  @Test
  void ejecutar_ConCandidatas_CreaYGuardaRankings() {
    DonacionSegmentada donacionMock = mock(DonacionSegmentada.class);
    EntidadBeneficiaria entidadMock = mock(EntidadBeneficiaria.class);
    NecesidadMaterial necesidadMock = mock(NecesidadMaterial.class);

    RankingNecesidades rankingMock = mock(RankingNecesidades.class);
    when(rankingMock.getRankingNecesidades()).thenReturn(List.of(necesidadMock));

    List<DonacionSegmentada> donacionesPendientes = List.of(donacionMock);
    List<EntidadBeneficiaria> entidades = List.of(entidadMock);
    List<RankingNecesidades> rankingsDevueltos = List.of(rankingMock);

    when(donacionRepo.findByTipoEstado(TipoEstadoDonacion.EN_DEPOSITO))
        .thenReturn(donacionesPendientes);
    when(entidadRepo.findAll()).thenReturn(entidades);
    when(asignador.asignar(donacionMock, entidades)).thenReturn(rankingsDevueltos);

    BatchJobResult result = asignacionJob.ejecutar();

    assertTrue(result.exitoso());
    assertEquals(1, result.elementosProcesados());
    assertEquals(0, result.errores());
    assertEquals("Matchmaking completado: 1 donación en depósito evaluada.", result.detalle());

    verify(rankingNecesidadesRepository, times(1)).save(rankingMock);
  }

  @Test
  void ejecutar_SinCandidatas_NoIncrementaErroresYReportaSinCompatibles() {
    DonacionSegmentada donacionMock = mock(DonacionSegmentada.class);
    EntidadBeneficiaria entidadMock = mock(EntidadBeneficiaria.class);

    List<DonacionSegmentada> donacionesPendientes = List.of(donacionMock);
    List<EntidadBeneficiaria> entidades = List.of(entidadMock);

    List<RankingNecesidades> rankingsVacios = List.of();

    when(donacionRepo.findByTipoEstado(TipoEstadoDonacion.EN_DEPOSITO))
        .thenReturn(donacionesPendientes);
    when(entidadRepo.findAll()).thenReturn(entidades);
    when(asignador.asignar(donacionMock, entidades)).thenReturn(rankingsVacios);

    BatchJobResult result = asignacionJob.ejecutar();

    assertTrue(result.exitoso());
    assertEquals(1, result.elementosProcesados());
    assertEquals(0, result.errores());
    assertTrue(result.detalle().contains("1 sin necesidades compatibles"));
    assertFalse(result.detalle().contains("error"));

    verify(rankingNecesidadesRepository, never()).save(any());
  }

  @Test
  void ejecutar_ConExcepcionReal_IncrementaErrores() {
    DonacionSegmentada donacionMock = mock(DonacionSegmentada.class);
    EntidadBeneficiaria entidadMock = mock(EntidadBeneficiaria.class);

    when(donacionRepo.findByTipoEstado(TipoEstadoDonacion.EN_DEPOSITO))
        .thenReturn(List.of(donacionMock));
    when(entidadRepo.findAll()).thenReturn(List.of(entidadMock));
    when(asignador.asignar(donacionMock, List.of(entidadMock)))
        .thenThrow(new IllegalStateException("Fallo inesperado"));

    BatchJobResult result = asignacionJob.ejecutar();

    assertTrue(result.exitoso());
    assertEquals(1, result.elementosProcesados());
    assertEquals(1, result.errores());
    assertTrue(result.detalle().contains("1 error"));
  }

  @Test
  void reservaEjecucion_ImpideConcurrenciaYLiberaAlFinalizar() {
    assertFalse(asignacionJob.estaEjecutando());
    assertTrue(asignacionJob.intentarReservarEjecucion());
    assertTrue(asignacionJob.estaEjecutando());
    assertFalse(asignacionJob.intentarReservarEjecucion());

    BatchJobResult omitido = asignacionJob.ejecutar();
    assertFalse(omitido.exitoso());
    assertTrue(omitido.detalle().contains("ya hay una ejecución en curso"));
    assertTrue(asignacionJob.estaEjecutando());

    when(donacionRepo.findByTipoEstado(TipoEstadoDonacion.EN_DEPOSITO)).thenReturn(List.of());
    when(entidadRepo.findAll()).thenReturn(List.of());

    BatchJobResult completado = asignacionJob.ejecutarReservado();
    assertTrue(completado.exitoso());
    assertFalse(asignacionJob.estaEjecutando());

    assertTrue(asignacionJob.intentarReservarEjecucion());
    asignacionJob.liberarReserva();
    assertFalse(asignacionJob.estaEjecutando());
  }
}