package com.donatrack.serviciodonaciones.services;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.donaciones.FactoryDonacion;
import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.domain.donantes.Juridico;
import com.donatrack.serviciodonaciones.domain.donantes.Persona;
import com.donatrack.serviciodonaciones.dtos.bienes.BienDto;
import com.donatrack.serviciodonaciones.dtos.bienes.BienPostDto;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntranteDto;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntrantePostDto;
import com.donatrack.serviciodonaciones.exceptions.DonacionNullException;
import com.donatrack.serviciodonaciones.exceptions.DonanteNullException;
import com.donatrack.serviciodonaciones.exceptions.SubcategoriaNullException;
import com.donatrack.serviciodonaciones.mappers.BienMapper;
import com.donatrack.serviciodonaciones.mappers.DonacionEntranteMapper;
import com.donatrack.serviciodonaciones.mappers.DonacionSegmentadaMapper;
import com.donatrack.serviciodonaciones.mappers.DonanteMapper;
import com.donatrack.serviciodonaciones.repositories.DonacionRepository;
import com.donatrack.serviciodonaciones.repositories.DonanteRepository;
import com.donatrack.serviciodonaciones.repositories.SubcategoriaRepository;
import com.donatrack.serviciodonaciones.services.implem.DonacionServiceImplem;

import com.donatrack.serviciodonaciones.services.strategies.TransicionStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DonacionServiceTest
{

  @Mock
  private DonacionRepository donacionRepository;

  @Mock
  private DonanteRepository donanteRepository;

  @Mock
  private FactoryDonacion factoryDonacion;

  @Mock
  private SubcategoriaRepository subcategoriaRepository;

  @Mock
  private BienMapper bienMapper;

  @Mock
  private DonacionEntranteMapper donacionEntranteMapper;

  @Mock
  private List<TransicionStrategy> strategies;

  @Mock
  private DonacionSegmentadaMapper donacionSegmentadaMapper;

  @Mock
  private DonanteMapper donanteMapper;

  @InjectMocks
  private DonacionServiceImplem donacionService;

  // Tests para createDonacion()

  @Test
  void createDonacion_ShouldThrowDonanteNullException_IfDonanteWasNotFound()
  {
    // Arrange
    Long donanteId = 1L;
    List<BienPostDto> bienes = List.of(
        new BienPostDto("a", "a", "a", 12, "Fideos", true, true, LocalDate.now())
    );
    var dto = new DonacionEntrantePostDto(donanteId, "Descripcion donacion", bienes);

    when(donanteRepository.getDonante(donanteId)).thenReturn(null);

    // Act & Assert
    assertThatThrownBy(() -> donacionService.createDonacion(dto))
        .isInstanceOf(DonanteNullException.class)
        .hasMessageContaining("The Donante was not found");

    verify(donacionRepository, never()).createDonacion(any());
  }

  @Test
  void createDonacion_ShouldThrowSubcategoriaNullException_IfSubcategoriaWasNotFound()
  {
    // Arrange
    Long donanteId = 1L;
    String subcategoriaId = "Fideos";

    List<BienPostDto> bienes = List.of(
        new BienPostDto("a", "a", "a", 12, subcategoriaId, true, true, LocalDate.now())
    );
    var dto = new DonacionEntrantePostDto(donanteId, "Descripcion donacion", bienes);

    Donante persona = new Persona("Juan", 12345678, donanteId);

    when(donanteRepository.getDonante(donanteId)).thenReturn(persona);
    when(subcategoriaRepository.getSubcategoria(subcategoriaId)).thenReturn(null);

    // Act & Assert
    assertThatThrownBy(() -> donacionService.createDonacion(dto))
        .isInstanceOf(SubcategoriaNullException.class)
        .hasMessageContaining("The subcategory cannot be null");

    verify(donacionRepository, never()).createDonacion(any());
  }

  @Test
  void createDonacion_ShouldCreateDonacionAndReturnDto_WhenValidDataProvided_WithDonantePersona()
  {
    // Arrange
    Long donanteId = 1L;
    String subcategoriaId = "Fideos";

    BienPostDto bienPostDto = new BienPostDto("a", "a", "a", 12, subcategoriaId, true, true, LocalDate.now());
    var dto = new DonacionEntrantePostDto(donanteId, "Test Donacion Persona", List.of(bienPostDto));

    Donante persona = new Persona("Ana", 87654321, donanteId);

    Subcategoria subcategoriaMock = mock(Subcategoria.class);
    Bien bienMock = mock(Bien.class);
    DonacionEntrante donacionEntranteMock = mock(DonacionEntrante.class);
    List<DonacionSegmentada> donacionesSegmentadasMock = new ArrayList<>();
    DonacionEntranteDto expectedDto = mock(DonacionEntranteDto.class);

    when(donacionEntranteMock.getBienes()).thenReturn(List.of(bienMock));
    when(donacionEntranteMock.getDonante()).thenReturn(persona);
    when(donacionEntranteMock.getDescripcion()).thenReturn("Test Donacion Persona");

    when(donanteRepository.getDonante(donanteId)).thenReturn(persona);
    when(subcategoriaRepository.getSubcategoria(subcategoriaId)).thenReturn(subcategoriaMock);
    when(bienMapper.bienPostDtoToBien(bienPostDto, subcategoriaMock)).thenReturn(bienMock);

    when(donacionEntranteMapper.donacionEntrantePostDtoToDonacionEntrante(eq(dto), eq(persona), anyList()))
        .thenReturn(donacionEntranteMock);

    when(donacionRepository.createDonacion(donacionEntranteMock)).thenReturn(donacionEntranteMock);

    when(factoryDonacion.crearDonacionesSegmentadas(anyList(), eq(persona), eq("Test Donacion Persona")))
        .thenReturn(donacionesSegmentadasMock);

    when(bienMapper.bienToBienDto(bienMock)).thenReturn(mock(BienDto.class));
    when(donacionEntranteMapper.donacionEntranteToDonacionEntranteDto(eq(donacionEntranteMock), any(), anyList()))
        .thenReturn(expectedDto);

    // Act
    DonacionEntranteDto result = donacionService.createDonacion(dto);

    // Assert
    assertThat(result).isNotNull();
    assertThat(result).isEqualTo(expectedDto);
    verify(donacionRepository, times(1)).createDonacion(donacionEntranteMock);
    verify(donacionRepository, times(1)).createDonacionSegmentada(donacionesSegmentadasMock);
  }

  // Tests para getDonacion()

  @Test
  void getDonacion_ShouldThrowDonacionNullException_IfDonacionWasNotFound()
  {
    // Arrange
    Long donacionId = 99L;
    when(donacionRepository.getDonacion(donacionId)).thenReturn(null);

    // Act & Assert
    assertThatThrownBy(() -> donacionService.getDonacion(donacionId))
        .isInstanceOf(DonacionNullException.class)
        .hasMessageContaining("The Donacion was not found");
  }

  @Test
  void getDonacion_ShouldReturnDto_WhenDonacionExists_WithDonanteJuridico()
  {
    // Arrange
    Long donacionId = 10L;
    Long donanteId = 2L;

    Donante empresa = new Juridico("TechCorp S.A.", donanteId);

    DonacionEntrante donacionMock = mock(DonacionEntrante.class);
    Bien bienMock = mock(Bien.class);
    DonacionEntranteDto expectedDto = mock(DonacionEntranteDto.class);

    when(donacionMock.getDonante()).thenReturn(empresa);
    when(donacionMock.getBienes()).thenReturn(List.of(bienMock));

    when(donacionRepository.getDonacion(donacionId)).thenReturn(donacionMock);
    when(bienMapper.bienToBienDto(bienMock)).thenReturn(mock(BienDto.class));
    when(donacionEntranteMapper.donacionEntranteToDonacionEntranteDto(eq(donacionMock), any(), anyList()))
        .thenReturn(expectedDto);

    // Act
    DonacionEntranteDto result = donacionService.getDonacion(donacionId);

    // Assert
    assertThat(result).isNotNull();
    assertThat(result).isEqualTo(expectedDto);
    verify(donacionRepository, times(1)).getDonacion(donacionId);
  }
}