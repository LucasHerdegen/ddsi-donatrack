package com.donatrack.serviciodonaciones.services;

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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AsignacionDonacionesJobTest {

  @Mock
  private AsignadorDonaciones asignador;

  @Mock
  private DonacionSegmentadaRepository donacionRepo;

  @Mock
  private EntidadBeneficiariaRepository entidadRepo;

  @Mock
  private RankingNecesidadesRepository rankingNecesidadesRepository; // Reemplazamos al viejo sugerenciaRepo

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

    when(donacionRepo.findByTipoEstado(TipoEstadoDonacion.EN_DEPOSITO)).thenReturn(donacionesPendientes);
    when(entidadRepo.findAll()).thenReturn(entidades);
    when(asignador.asignar(donacionMock, entidades)).thenReturn(rankingsDevueltos);

    BatchJobResult result = asignacionJob.ejecutar();

    assertTrue(result.exitoso());
    assertEquals(1, result.elementosProcesados());
    assertEquals(0, result.errores());

    verify(rankingNecesidadesRepository, times(1)).save(rankingMock);
  }

  @Test
  void ejecutar_SinCandidatas_IncrementaErrores() {
    DonacionSegmentada donacionMock = mock(DonacionSegmentada.class);
    EntidadBeneficiaria entidadMock = mock(EntidadBeneficiaria.class);

    List<DonacionSegmentada> donacionesPendientes = List.of(donacionMock);
    List<EntidadBeneficiaria> entidades = List.of(entidadMock);

    List<RankingNecesidades> rankingsVacios = List.of();

    when(donacionRepo.findByTipoEstado(TipoEstadoDonacion.EN_DEPOSITO)).thenReturn(donacionesPendientes);
    when(entidadRepo.findAll()).thenReturn(entidades);
    when(asignador.asignar(donacionMock, entidades)).thenReturn(rankingsVacios);

    BatchJobResult result = asignacionJob.ejecutar();

    assertTrue(result.exitoso());
    assertEquals(1, result.elementosProcesados());

    assertEquals(1, result.errores());

    verify(rankingNecesidadesRepository, never()).save(any());
  }
}