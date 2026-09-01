package com.donatrack.serviciodonaciones.services;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.RankingNecesidades;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.RankingNecesidadesDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.mappers.DonacionSegmentadaMapper;
import com.donatrack.serviciodonaciones.mappers.NecesidadMapper;
import com.donatrack.serviciodonaciones.mappers.RankingNecesidadesMapper;
import com.donatrack.serviciodonaciones.repositories.RankingNecesidadesRepository;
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
}
