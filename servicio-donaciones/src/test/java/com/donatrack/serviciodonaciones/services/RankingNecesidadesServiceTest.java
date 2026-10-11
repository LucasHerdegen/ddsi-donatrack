package com.donatrack.serviciodonaciones.services;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.RankingNecesidades;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.RankingNecesidadesDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.mappers.DonacionSegmentadaMapper;
import com.donatrack.serviciodonaciones.mappers.NecesidadMapper;
import com.donatrack.serviciodonaciones.mappers.RankingNecesidadesMapper;
import com.donatrack.serviciodonaciones.repositories.DonacionSegmentadaRepository;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import com.donatrack.serviciodonaciones.repositories.NecesidadMaterialRepository;
import com.donatrack.serviciodonaciones.repositories.RankingNecesidadesRepository;
import com.donatrack.serviciodonaciones.services.DonacionService;
import com.donatrack.serviciodonaciones.services.implem.RankingNecesidadesServiceImplem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RankingNecesidadesServiceTest {

  @Mock
  private RankingNecesidadesRepository rankingRepository;

  @Mock
  private RankingNecesidadesMapper rankingMapper;

  @Mock
  private DonacionSegmentadaMapper donacionMapper;

  @Mock
  private NecesidadMapper necesidadMapper;

  @Mock
  private DonacionSegmentadaRepository donacionSegmentadaRepository;

  @Mock
  private NecesidadMaterialRepository necesidadMaterialRepository;

  @Mock
  private EntidadBeneficiariaRepository entidadBeneficiariaRepository;

  @Mock
  private DonacionService donacionService;

  @InjectMocks
  private RankingNecesidadesServiceImplem rankingService;

  @Test
  void getRanking_CuandoRankingExiste_DevuelveDto() {
    Long id = 1L;
    RankingNecesidades rankingMock = mock(RankingNecesidades.class);
    DonacionSegmentada donacionMock = mock(DonacionSegmentada.class);
    NecesidadMaterial necesidadMock = mock(NecesidadMaterial.class);

    DonacionSegmentadaDto donacionDtoMock = mock(DonacionSegmentadaDto.class);
    RankingNecesidadesDto expectedDto = mock(RankingNecesidadesDto.class);

    when(rankingRepository.findById(id)).thenReturn(Optional.of(rankingMock));

    when(rankingMock.getDonacion()).thenReturn(donacionMock);
    when(rankingMock.getRankingNecesidades()).thenReturn(List.of(necesidadMock));

    when(donacionMapper.donacionSegmentadaToDonacionSegmentadaDto(donacionMock, null, null)).thenReturn(donacionDtoMock);
    when(rankingMapper.rankingNecesidadesToRankingNecesidadesDto(eq(rankingMock), eq(donacionDtoMock), anyList())).thenReturn(expectedDto);

    RankingNecesidadesDto result = rankingService.getRanking(id);

    assertNotNull(result);
    assertEquals(expectedDto, result);
    verify(necesidadMapper, times(1)).necesidadToNecesidadDto(necesidadMock);
    verify(rankingMapper, times(1)).rankingNecesidadesToRankingNecesidadesDto(eq(rankingMock), eq(donacionDtoMock), anyList());
  }

  @Test
  void getRanking_CuandoRankingNoExiste_ThrowsRuntimeException() {
    Long id = 1L;

    when(rankingRepository.findById(id)).thenReturn(Optional.empty());

    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      rankingService.getRanking(id);
    });

    assertTrue(exception.getMessage().contains("no encontrado"));

    verify(donacionMapper, never()).donacionSegmentadaToDonacionSegmentadaDto(any(), any(), any());
  }

  @Test
  void getRankingsPorDonacion_CuandoExistenRankings_DevuelveLista() {
    Long donacionId = 10L;
    RankingNecesidades rankingMock = mock(RankingNecesidades.class);
    DonacionSegmentada donacionMock = mock(DonacionSegmentada.class);
    NecesidadMaterial necesidadMock = mock(NecesidadMaterial.class);

    DonacionSegmentadaDto donacionDtoMock = mock(DonacionSegmentadaDto.class);
    RankingNecesidadesDto expectedDto = mock(RankingNecesidadesDto.class);

    when(rankingRepository.findByDonacionId(donacionId)).thenReturn(List.of(rankingMock));
    when(rankingMock.getDonacion()).thenReturn(donacionMock);
    when(rankingMock.getRankingNecesidades()).thenReturn(List.of(necesidadMock));

    when(donacionMapper.donacionSegmentadaToDonacionSegmentadaDto(donacionMock, null, null)).thenReturn(donacionDtoMock);
    when(rankingMapper.rankingNecesidadesToRankingNecesidadesDto(eq(rankingMock), eq(donacionDtoMock), anyList())).thenReturn(expectedDto);

    List<RankingNecesidadesDto> result = rankingService.getRankingsPorDonacion(donacionId);

    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(expectedDto, result.get(0));
  }

  @Test
  void getRankingsPorDonacion_CuandoNoExistenRankings_DevuelveListaVacia() {
    Long donacionId = 10L;

    when(rankingRepository.findByDonacionId(donacionId)).thenReturn(List.of());

    List<RankingNecesidadesDto> result = rankingService.getRankingsPorDonacion(donacionId);

    assertNotNull(result);
    assertTrue(result.isEmpty());
  }

  @Test
  void asignarDonacionANecesidad_CuandoExisteDonacionYNecesidad_AsignaCorrectamente() {
    Long donacionId = 1L;
    Long necesidadId = 2L;

    DonacionSegmentada donacionMock = mock(DonacionSegmentada.class);
    NecesidadMaterial necesidadMock = mock(NecesidadMaterial.class);
    com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria entidadMock =
        mock(com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria.class);
    DonacionSegmentadaDto donacionDtoMock = mock(DonacionSegmentadaDto.class);

    when(donacionSegmentadaRepository.findById(donacionId)).thenReturn(Optional.of(donacionMock));
    when(necesidadMaterialRepository.findById(necesidadId)).thenReturn(Optional.of(necesidadMock));
    when(entidadBeneficiariaRepository.findByNecesidadId(necesidadId)).thenReturn(Optional.of(entidadMock));
    when(entidadMock.getId()).thenReturn(5L);
    when(donacionService.changeDonacionState(eq(donacionId), any())).thenReturn(donacionDtoMock);

    DonacionSegmentadaDto resultado = rankingService.asignarDonacionANecesidad(donacionId, necesidadId);

    assertNotNull(resultado);
    assertEquals(donacionDtoMock, resultado);
    verify(necesidadMock, times(1)).asignarDonacion(donacionMock);
    verify(necesidadMaterialRepository, times(1)).save(necesidadMock);
    verify(donacionService, times(1)).changeDonacionState(eq(donacionId), any());
  }

  @Test
  void asignarDonacionANecesidad_CuandoNoExisteDonacion_ThrowsException() {
    Long donacionId = 1L;
    Long necesidadId = 2L;

    when(donacionSegmentadaRepository.findById(donacionId)).thenReturn(Optional.empty());

    assertThrows(RuntimeException.class, () -> {
      rankingService.asignarDonacionANecesidad(donacionId, necesidadId);
    });
  }

  @Test
  void asignarDonacionANecesidad_CuandoNoExisteNecesidad_ThrowsException() {
    Long donacionId = 1L;
    Long necesidadId = 2L;
    DonacionSegmentada donacionMock = mock(DonacionSegmentada.class);

    when(donacionSegmentadaRepository.findById(donacionId)).thenReturn(Optional.of(donacionMock));
    when(necesidadMaterialRepository.findById(necesidadId)).thenReturn(Optional.empty());

    assertThrows(RuntimeException.class, () -> {
      rankingService.asignarDonacionANecesidad(donacionId, necesidadId);
    });
  }
}
