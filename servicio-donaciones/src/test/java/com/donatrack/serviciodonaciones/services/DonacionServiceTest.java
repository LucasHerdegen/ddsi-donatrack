package com.donatrack.serviciodonaciones.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import com.donatrack.serviciodonaciones.domain.donaciones.Categoria;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.donaciones.SegmentadorDonaciones;
import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.domain.donantes.TipoDonante;
import com.donatrack.serviciodonaciones.dtos.bienes.BienPostDto;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntranteDto;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntrantePostDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaQuery;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
import com.donatrack.serviciodonaciones.events.DonacionCreadaEvent;
import com.donatrack.serviciodonaciones.exceptions.DonacionNullException;
import com.donatrack.serviciodonaciones.exceptions.DonanteNullException;
import com.donatrack.serviciodonaciones.exceptions.InvalidTransitionException;
import com.donatrack.serviciodonaciones.exceptions.SubcategoriaNullException;
import com.donatrack.serviciodonaciones.mappers.BienMapper;
import com.donatrack.serviciodonaciones.mappers.DonacionEntranteMapper;
import com.donatrack.serviciodonaciones.mappers.DonacionSegmentadaMapper;
import com.donatrack.serviciodonaciones.mappers.DonanteMapper;
import com.donatrack.serviciodonaciones.repositories.DonacionEntranteRepository;
import com.donatrack.serviciodonaciones.repositories.DonacionSegmentadaRepository;
import com.donatrack.serviciodonaciones.repositories.DonanteRepository;
import com.donatrack.serviciodonaciones.repositories.SubcategoriaRepository;
import com.donatrack.serviciodonaciones.services.ObjectStorageService;
import com.donatrack.serviciodonaciones.services.implem.DonacionServiceImplem;
import com.donatrack.serviciodonaciones.services.strategies.TransicionStrategy;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

@ExtendWith(MockitoExtension.class)
class DonacionServiceTest
{

  @Mock
  private DonacionEntranteRepository donacionEntranteRepository;

  @Mock
  private DonacionSegmentadaRepository donacionSegmentadaRepository;

  @Mock
  private DonanteRepository donanteRepository;

  @Mock
  private SegmentadorDonaciones factoryDonacion;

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

  @Mock
  private ApplicationEventPublisher eventPublisher;

  @InjectMocks
  private DonacionServiceImplem donacionService;

  // Tests para createDonacion()

  @Test
  void createDonacion_ShouldThrowDonanteNullException_IfDonanteWasNotFound()
  {
    // Arrange
    Long donanteId = 1L;
    List<BienPostDto> bienes = List.of(
        new BienPostDto(
            "a", "https://cdn.donatrack.org/a.jpg", "a", 12, "Fideos", true, true, LocalDate.now())
    );
    var dto = new DonacionEntrantePostDto(donanteId, "Descripcion donacion", bienes);

    when(donanteRepository.findById(donanteId)).thenReturn(Optional.empty());

    // Act & Assert
    assertThatThrownBy(() -> donacionService.createDonacion(dto))
        .isInstanceOf(DonanteNullException.class)
        .hasMessageContaining("El donante no fue encontrado");

    verify(donacionEntranteRepository, never()).save(any());
  }

  @Test
  void createDonacion_ShouldThrowDonanteNullException_IfDonanteIdIsNull()
  {
    // Arrange
    List<BienPostDto> bienes = List.of(
        new BienPostDto(
            "a", "https://cdn.donatrack.org/a.jpg", "a", 12, "Fideos", true, true, LocalDate.now())
    );
    var dto = new DonacionEntrantePostDto(null, "Descripcion donacion", bienes);

    // Act & Assert
    assertThatThrownBy(() -> donacionService.createDonacion(dto))
        .isInstanceOf(DonanteNullException.class)
        .hasMessageContaining("El donante no fue encontrado");

    verify(donacionEntranteRepository, never()).save(any());
  }

  @Test
  void createDonacion_ShouldThrowSubcategoriaNullException_IfSubcategoriaWasNotFound()
  {
    // Arrange
    Long donanteId = 1L;
    String subcategoriaNombre = "Fideos";

    List<BienPostDto> bienes = List.of(
        new BienPostDto(
            "a",
            "https://cdn.donatrack.org/a.jpg",
            "a",
            12,
            subcategoriaNombre,
            true,
            true,
            LocalDate.now())
    );
    var dto = new DonacionEntrantePostDto(donanteId, "Descripcion donacion", bienes);

    Donante persona = Donante.builder().nombre("Juan").documento(12345678L).id(donanteId)
        .tipoDonante(TipoDonante.PERSONA).build();

    when(donanteRepository.findById(donanteId)).thenReturn(Optional.of(persona));
    when(subcategoriaRepository.findByNombre(subcategoriaNombre)).thenReturn(null);

    // Act & Assert
    assertThatThrownBy(() -> donacionService.createDonacion(dto))
        .isInstanceOf(SubcategoriaNullException.class)
        .hasMessageContaining("La subcategoría 'Fideos' no existe.");

    verify(donacionEntranteRepository, never()).save(any());
  }

  @Test
  void createDonacion_ShouldCreateDonacionAndReturnDto_WhenValidDataProvided_WithDonantePersona()
  {
    // Arrange
    Long donanteId = 1L;
    String subcategoriaNombre = "Fideos";

    BienPostDto bienPostDto = new BienPostDto(
        "a",
        "https://cdn.donatrack.org/a.jpg",
        "a",
        12,
        subcategoriaNombre,
        true,
        true,
        LocalDate.now());
    var dto = new DonacionEntrantePostDto(donanteId, "Test Donacion Persona", List.of(bienPostDto));

    Donante persona = Donante.builder().nombre("Ana").documento(87654321L).id(donanteId)
        .tipoDonante(TipoDonante.PERSONA).build();

    Subcategoria subcategoriaMock = mock(Subcategoria.class);
    Bien bienMock = mock(Bien.class);
    DonacionEntrante donacionEntranteMock = mock(DonacionEntrante.class);
    DonacionSegmentada donacionSegmentadaMock = mock(DonacionSegmentada.class);
    List<DonacionSegmentada> donacionesSegmentadasMock = List.of(donacionSegmentadaMock);
    DonacionEntranteDto expectedDto = mock(DonacionEntranteDto.class);

    when(donacionSegmentadaMock.getId()).thenReturn(1L);
    when(donacionSegmentadaMock.getSubcategoria()).thenReturn(subcategoriaMock);
    when(subcategoriaMock.getCategoria()).thenReturn(mock(Categoria.class));
    when(donacionSegmentadaMock.getSubcategoria().getCategoria().getNombre()).thenReturn("Comida");
    when(donacionSegmentadaMock.cantidad()).thenReturn(10);
    when(donacionSegmentadaMock.getFechaIngreso()).thenReturn(LocalDate.now());

    when(donanteRepository.findById(donanteId)).thenReturn(Optional.of(persona));
    when(subcategoriaRepository.findByNombre(subcategoriaNombre)).thenReturn(subcategoriaMock);
    when(bienMapper.bienPostDtoToBien(bienPostDto, subcategoriaMock)).thenReturn(bienMock);

    when(donacionEntranteRepository.save(any())).thenReturn(donacionEntranteMock);

    when(factoryDonacion.crearDonacionesSegmentadas(anyList(), eq(persona), eq("Test Donacion Persona")))
        .thenReturn(donacionesSegmentadasMock);

    when(donacionEntranteMapper.donacionEntranteToDonacionEntranteDto(eq(donacionEntranteMock)))
        .thenReturn(expectedDto);

    // Act
    DonacionEntranteDto result = donacionService.createDonacion(dto);

    // Assert
    assertThat(result).isNotNull();
    assertThat(result).isEqualTo(expectedDto);
    verify(donacionEntranteRepository, times(1)).save(any());
    verify(donacionSegmentadaRepository, times(1)).saveAll(donacionesSegmentadasMock);
    verify(eventPublisher, times(1)).publishEvent(any(DonacionCreadaEvent.class));
  }

  // Tests para getDonacion()

  @Test
  void getDonacion_ShouldThrowDonacionNullException_IfDonacionWasNotFound()
  {
    // Arrange
    Long donacionId = 99L;
    when(donacionEntranteRepository.findById(donacionId)).thenReturn(Optional.empty());

    // Act & Assert
    assertThatThrownBy(() -> donacionService.getDonacion(donacionId))
        .isInstanceOf(DonacionNullException.class)
        .hasMessageContaining("La donacion no fue encontrada");
  }

  @Test
  void getDonacion_ShouldReturnDto_WhenDonacionExists_WithDonanteJuridico()
  {
    // Arrange
    Long donacionId = 10L;
    Long donanteId = 2L;

    Donante empresa = Donante.builder().razonSocial("TechCorp S.A.").id(donanteId).tipoDonante(TipoDonante.EMPRESA)
        .build();

    DonacionEntrante donacionMock = mock(DonacionEntrante.class);
    DonacionEntranteDto expectedDto = mock(DonacionEntranteDto.class);

    when(donacionEntranteRepository.findById(donacionId)).thenReturn(Optional.of(donacionMock));
    when(donacionEntranteMapper.donacionEntranteToDonacionEntranteDto(eq(donacionMock)))
        .thenReturn(expectedDto);

    // Act
    DonacionEntranteDto result = donacionService.getDonacion(donacionId);

    // Assert
    assertThat(result).isNotNull();
    assertThat(result).isEqualTo(expectedDto);
    verify(donacionEntranteRepository, times(1)).findById(donacionId);
  }

  // Tests para changeDonacionState()

  @Test
  void changeDonacionState_ShouldThrowDonacionNullException_IfDonacionWasNotFound()
  {
    // Arrange
    Long donacionId = 1L;
    ComandoTransicionDto comando = mock(ComandoTransicionDto.class);
    when(donacionSegmentadaRepository.findById(donacionId)).thenReturn(Optional.empty());

    // Act & Assert
    assertThatThrownBy(() -> donacionService.changeDonacionState(donacionId, comando))
        .isInstanceOf(DonacionNullException.class)
        .hasMessageContaining("La donacion no fue encontrada");
  }

  @Test
  void changeDonacionState_ShouldThrowInvalidTransitionException_IfStrategyNotFound()
  {
    // Arrange
    Long donacionId = 1L;
    ComandoTransicionDto comando = mock(ComandoTransicionDto.class);
    when(comando.getAccion()).thenReturn(ComandoTransicion.ASIGNAR);

    DonacionSegmentada donacionMock = mock(DonacionSegmentada.class);
    when(donacionSegmentadaRepository.findById(donacionId)).thenReturn(Optional.of(donacionMock));

    // Act & Assert
    assertThatThrownBy(() -> donacionService.changeDonacionState(donacionId, comando))
        .isInstanceOf(InvalidTransitionException.class)
        .hasMessageContaining("The transition does not exist");
  }

  @Test
  void changeDonacionState_ShouldExecuteStrategyAndReturnDto_WhenValidDataProvided()
  {
    // Arrange
    Long donacionId = 1L;
    ComandoTransicionDto comandoDto = new ComandoTransicionDto(ComandoTransicion.ASIGNAR, "justificacion", 1L, null);

    DonacionSegmentada donacionMock = mock(DonacionSegmentada.class);
    TransicionStrategy strategyMock = mock(TransicionStrategy.class);
    when(strategyMock.getComando()).thenReturn(ComandoTransicion.ASIGNAR);

    // Necesito recrear el service con la estrategia ya que transicionStrategyMap se llena en el constructor
    DonacionServiceImplem manualService = new DonacionServiceImplem(
        donacionEntranteRepository, donacionSegmentadaRepository, donanteRepository, subcategoriaRepository,
        factoryDonacion,
        bienMapper, donacionEntranteMapper, List.of(strategyMock), donacionSegmentadaMapper,
        donanteMapper, eventPublisher
    );

    when(donacionSegmentadaRepository.findById(donacionId)).thenReturn(Optional.of(donacionMock));
    DonacionSegmentadaDto expectedDto = mock(DonacionSegmentadaDto.class);
    DonanteDto donanteDto = mock(DonanteDto.class);
    when(donanteMapper.donanteToDonanteDto(any())).thenReturn(donanteDto);
    DonacionEntrante entranteMock = mock(DonacionEntrante.class);

    when(donacionEntranteRepository.findByDonacionSegmentadaId(donacionId)).thenReturn(Optional.of(entranteMock));

    when(entranteMock.getDonante()).thenReturn(mock(Donante.class));
    when(entranteMock.getDescripcion()).thenReturn("desc");

    when(donacionSegmentadaMapper.donacionSegmentadaToDonacionSegmentadaDto(eq(donacionMock), any(), any())).thenReturn(
        expectedDto);

    // Act
    DonacionSegmentadaDto result = manualService.changeDonacionState(donacionId, comandoDto);

    // Assert
    assertThat(result).isNotNull();
    assertThat(result).isEqualTo(expectedDto);
    verify(strategyMock, times(1)).ejecutar(donacionMock, comandoDto);
  }

  // Tests para getDonacionesSegmentadas()

  @Test
  void getDonacionesSegmentadas_ShouldReturnListOfDtos()
  {
    // Arrange
    DonacionSegmentada donacionMock = mock(DonacionSegmentada.class);
    DonacionSegmentadaDto dtoMock = mock(DonacionSegmentadaDto.class);

    DonanteDto donanteDto = mock(DonanteDto.class);
    when(donanteMapper.donanteToDonanteDto(any())).thenReturn(donanteDto);

    Object[] row = new Object[]{donacionMock, mock(Donante.class), "desc"};
    Page<Object[]> page = new PageImpl<Object[]>(List.<Object[]>of(row));

    when(donacionEntranteRepository.findSegmentadasConFiltros(any(), any())).thenReturn(page);
    when(donacionSegmentadaMapper.donacionSegmentadaToDonacionSegmentadaDto(eq(donacionMock), any(), any())).thenReturn(
        dtoMock);

    // Act
    var query = new DonacionSegmentadaQuery();
    Page<DonacionSegmentadaDto> result = donacionService.getDonacionesSegmentadas(query);

    // Assert
    assertThat(result.getContent()).hasSize(1);
    assertThat(result.getContent().get(0)).isEqualTo(dtoMock);
    verify(donacionEntranteRepository, times(1)).findSegmentadasConFiltros(any(), any());
  }

  @Test
  void createDonacion_MultiplesFotos_SubeTodasYActualizaUrls()
  {
    ObjectStorageService storageMock = mock(ObjectStorageService.class);
    DonacionServiceImplem serviceConStorage = new DonacionServiceImplem(
        donacionEntranteRepository, donacionSegmentadaRepository, donanteRepository,
        subcategoriaRepository, factoryDonacion, bienMapper, donacionEntranteMapper,
        List.of(), donacionSegmentadaMapper, donanteMapper, eventPublisher, storageMock);

    Long donanteId = 4L;
    Donante persona = Donante.builder().nombre("Martín").documento(34125890L).id(donanteId)
        .tipoDonante(TipoDonante.PERSONA).build();
    Subcategoria subcategoria =
        new Subcategoria(30L, "Sillas y Bancos", mock(Categoria.class), "unidades");

    BienPostDto b1Dto = new BienPostDto(
        "Silla 1", "data:image/jpeg;base64,AAA", "Unidades", 2,
        "Sillas y Bancos", false, false, null);
    BienPostDto b2Dto = new BienPostDto(
        "Silla 2", "data:image/jpeg;base64,BBB", "Unidades", 3,
        "Sillas y Bancos", false, false, null);

    Bien bien1 = new Bien(null, "Silla 1", "data:image/jpeg;base64,AAA", "Unidades",
        2, subcategoria, false, false, null);
    Bien bien2 = new Bien(null, "Silla 2", "data:image/jpeg;base64,BBB", "Unidades",
        3, subcategoria, false, false, null);

    when(donanteRepository.findById(donanteId)).thenReturn(Optional.of(persona));
    when(subcategoriaRepository.findByNombre("Sillas y Bancos")).thenReturn(subcategoria);
    when(bienMapper.bienPostDtoToBien(b1Dto, subcategoria)).thenReturn(bien1);
    when(bienMapper.bienPostDtoToBien(b2Dto, subcategoria)).thenReturn(bien2);
    when(storageMock.almacenarImagen("data:image/jpeg;base64,AAA", "donaciones"))
        .thenReturn("https://cdn.example.com/1.jpg");
    when(storageMock.almacenarImagen("data:image/jpeg;base64,BBB", "donaciones"))
        .thenReturn("https://cdn.example.com/2.jpg");
    when(factoryDonacion.crearDonacionesSegmentadas(anyList(), eq(persona), any()))
        .thenReturn(List.of());
    when(donacionEntranteRepository.save(any())).thenReturn(mock(DonacionEntrante.class));
    when(donacionEntranteMapper.donacionEntranteToDonacionEntranteDto(any()))
        .thenReturn(mock(DonacionEntranteDto.class));

    serviceConStorage.createDonacion(
        new DonacionEntrantePostDto(donanteId, "Lote fotos", List.of(b1Dto, b2Dto)));

    assertThat(bien1.getFoto()).isEqualTo("https://cdn.example.com/1.jpg");
    assertThat(bien2.getFoto()).isEqualTo("https://cdn.example.com/2.jpg");
    verify(storageMock).almacenarImagen("data:image/jpeg;base64,AAA", "donaciones");
    verify(storageMock).almacenarImagen("data:image/jpeg;base64,BBB", "donaciones");
  }

  @Test
  void createDonacion_FotoInvalidaEnParalelo_PropagaIllegalArgumentException()
  {
    ObjectStorageService storageMock = mock(ObjectStorageService.class);
    DonacionServiceImplem serviceConStorage = new DonacionServiceImplem(
        donacionEntranteRepository, donacionSegmentadaRepository, donanteRepository,
        subcategoriaRepository, factoryDonacion, bienMapper, donacionEntranteMapper,
        List.of(), donacionSegmentadaMapper, donanteMapper, eventPublisher, storageMock);

    Long donanteId = 4L;
    Donante persona = Donante.builder().nombre("Martín").documento(34125890L).id(donanteId)
        .tipoDonante(TipoDonante.PERSONA).build();
    Subcategoria subcategoria =
        new Subcategoria(30L, "Sillas y Bancos", mock(Categoria.class), "unidades");

    BienPostDto b1Dto = new BienPostDto(
        "Silla 1", "data:image/jpeg;base64,AAA", "Unidades", 2,
        "Sillas y Bancos", false, false, null);
    BienPostDto b2Dto = new BienPostDto(
        "Silla 2", "data:image/jpeg;base64,BAD", "Unidades", 3,
        "Sillas y Bancos", false, false, null);

    Bien bien1 = new Bien(null, "Silla 1", "data:image/jpeg;base64,AAA", "Unidades",
        2, subcategoria, false, false, null);
    Bien bien2 = new Bien(null, "Silla 2", "data:image/jpeg;base64,BAD", "Unidades",
        3, subcategoria, false, false, null);

    when(donanteRepository.findById(donanteId)).thenReturn(Optional.of(persona));
    when(subcategoriaRepository.findByNombre("Sillas y Bancos")).thenReturn(subcategoria);
    when(bienMapper.bienPostDtoToBien(b1Dto, subcategoria)).thenReturn(bien1);
    when(bienMapper.bienPostDtoToBien(b2Dto, subcategoria)).thenReturn(bien2);
    when(storageMock.almacenarImagen("data:image/jpeg;base64,AAA", "donaciones"))
        .thenReturn("https://cdn.example.com/1.jpg");
    when(storageMock.almacenarImagen("data:image/jpeg;base64,BAD", "donaciones"))
        .thenThrow(new IllegalArgumentException("Foto inválida"));

    var dto = new DonacionEntrantePostDto(donanteId, "Lote fotos", List.of(b1Dto, b2Dto));
    assertThatThrownBy(() -> serviceConStorage.createDonacion(dto))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Foto inválida");
  }
}
