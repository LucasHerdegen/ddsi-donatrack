package com.donatrack.serviciodonaciones.services;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.SugerenciaAsignacion;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.SugerenciaAsignacionDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.exceptions.SugerenciaNullException;
import com.donatrack.serviciodonaciones.mappers.DonacionSegmentadaMapper;
import com.donatrack.serviciodonaciones.mappers.DonanteMapper;
import com.donatrack.serviciodonaciones.mappers.EntidadBeneficiariaMapper;
import com.donatrack.serviciodonaciones.mappers.SugerenciaAsignacionMapper;
import com.donatrack.serviciodonaciones.repositories.DonacionRepository;
import com.donatrack.serviciodonaciones.repositories.implem.SugerenciaRepositoryImplem;
import com.donatrack.serviciodonaciones.services.implem.SugerenciaAsignacionServiceImplem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SugerenciaAsignacionServiceTest {

  @Mock
  private SugerenciaRepositoryImplem sugerenciaRepository;
  @Mock
  private DonacionSegmentadaMapper donacionSegmentadaMapper;
  @Mock
  private EntidadBeneficiariaMapper entidadBeneficiariaMapper;
  @Mock
  private SugerenciaAsignacionMapper sugerenciaAsignacionMapper;
  @Mock
  private DonacionRepository donacionRepository;
  @Mock
  private DonanteMapper donanteMapper;

  @InjectMocks
  private SugerenciaAsignacionServiceImplem sugerenciaService;

  @Test
  void getSugerencia_CuandoSugerenciaExiste_DevuelveDto() {
    // Arrange
    Long id = 1L;
    SugerenciaAsignacion sugerenciaMock = mock(SugerenciaAsignacion.class);
    DonacionSegmentada donacionMock = mock(DonacionSegmentada.class);
    DonacionSegmentadaDto donacionDtoMock = mock(DonacionSegmentadaDto.class);
    SugerenciaAsignacionDto expectedDto = mock(SugerenciaAsignacionDto.class);
    EntidadBeneficiaria entidadMock = mock(EntidadBeneficiaria.class);

    when(sugerenciaRepository.getSugerencia(id)).thenReturn(sugerenciaMock);
    when(sugerenciaMock.getDonacion()).thenReturn(donacionMock);
    when(sugerenciaMock.getEntidadesSugeridas()).thenReturn(List.of(entidadMock));
    
    DonacionEntrante entranteMock = mock(DonacionEntrante.class);
    when(donacionRepository.getDonaciones()).thenReturn(List.of(entranteMock));
    when(entranteMock.getDonacionesSegmentadas()).thenReturn(List.of(donacionMock));
    
    when(donacionSegmentadaMapper.donacionSegmentadaToDonacionSegmentadaDto(eq(donacionMock), any(), any())).thenReturn(donacionDtoMock);
    when(sugerenciaAsignacionMapper.sugerenciaToSugerenciaDto(eq(sugerenciaMock), eq(donacionDtoMock), anyList())).thenReturn(expectedDto);

    // Act
    SugerenciaAsignacionDto result = sugerenciaService.getSugerencia(id);

    // Assert
    assertNotNull(result);
    assertEquals(expectedDto, result);
    verify(entidadBeneficiariaMapper, times(1)).entidadToEntidadDto(entidadMock);
    verify(sugerenciaAsignacionMapper, times(1)).sugerenciaToSugerenciaDto(eq(sugerenciaMock), eq(donacionDtoMock), anyList());
  }

  @Test
  void getSugerencia_CuandoSugerenciaNoExiste_ThrowsExceptionNotFound() {
    // Arrange
    Long id = 1L;
    when(sugerenciaRepository.getSugerencia(id)).thenReturn(null);

    // Act y Assert
    SugerenciaNullException exception = assertThrows(SugerenciaNullException.class, () -> {
      sugerenciaService.getSugerencia(id);
    });
    assertEquals("Sugerencia was not found", exception.getMessage());
  }
}
