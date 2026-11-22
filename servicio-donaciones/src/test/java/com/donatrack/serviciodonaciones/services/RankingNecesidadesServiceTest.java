package com.donatrack.serviciodonaciones.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.RankingNecesidadItem;
import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.RankingNecesidades;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.RankingNecesidadesDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.donatrack.serviciodonaciones.exceptions.InvalidTransitionException;
import com.donatrack.serviciodonaciones.mappers.DonacionSegmentadaMapper;
import com.donatrack.serviciodonaciones.mappers.DonanteMapper;
import com.donatrack.serviciodonaciones.mappers.NecesidadMapper;
import com.donatrack.serviciodonaciones.mappers.RankingNecesidadesMapper;
import com.donatrack.serviciodonaciones.repositories.DonacionEntranteRepository;
import com.donatrack.serviciodonaciones.repositories.DonacionSegmentadaRepository;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import com.donatrack.serviciodonaciones.repositories.NecesidadMaterialRepository;
import com.donatrack.serviciodonaciones.repositories.RankingNecesidadesRepository;
import com.donatrack.serviciodonaciones.services.implem.RankingNecesidadesServiceImplem;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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

  @Mock
  private DonacionEntranteRepository donacionEntranteRepository;

  @Mock
  private DonanteMapper donanteMapper;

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
    when(entidadBeneficiariaRepository.findAll()).thenReturn(List.of());
    when(rankingMock.getDonacion()).thenReturn(donacionMock);
    when(rankingMock.getItems()).thenReturn(List.of());
    when(rankingMock.getRankingNecesidades()).thenReturn(List.of(necesidadMock));

    when(donacionMapper.donacionSegmentadaToDonacionSegmentadaDto(donacionMock, null, null))
        .thenReturn(donacionDtoMock);
    when(rankingMapper.rankingNecesidadesToRankingNecesidadesDto(
        eq(rankingMock), eq(donacionDtoMock), anyList())).thenReturn(expectedDto);

    RankingNecesidadesDto result = rankingService.getRanking(id);

    assertNotNull(result);
    assertEquals(expectedDto, result);
    verify(necesidadMapper, times(1)).necesidadToNecesidadDto(necesidadMock);
    verify(rankingMapper, times(1))
        .rankingNecesidadesToRankingNecesidadesDto(eq(rankingMock), eq(donacionDtoMock), anyList());
  }

  @Test
  void getRanking_CuandoRankingNoExiste_ThrowsRuntimeException() {
    Long id = 1L;

    when(rankingRepository.findById(id)).thenReturn(Optional.empty());

    RuntimeException exception = assertThrows(
        RuntimeException.class,
        () -> rankingService.getRanking(id));

    assertTrue(exception.getMessage().contains("no encontrado"));
    verify(donacionMapper, never()).donacionSegmentadaToDonacionSegmentadaDto(any(), any(), any());
  }

  @Test
  @DisplayName("Happy Path: getRankingsPorDonacion mapea ítems con entidad y detalle de puntaje")
  void getRankingsPorDonacion_CuandoExistenRankings_DevuelveLista() {
    Long donacionId = 10L;
    RankingNecesidades ranking = new RankingNecesidades();
    ranking.setId(5L);
    DonacionSegmentada donacion = new DonacionSegmentada();
    donacion.setId(donacionId);
    ranking.setDonacion(donacion);

    NecesidadMaterial necesidad = new NecesidadMaterial();
    necesidad.setId(99L);
    RankingNecesidadItem item =
        new RankingNecesidadItem(ranking, necesidad, 1, 0.91, "Similitud 95%", true);
    ranking.setItems(List.of(item));

    EntidadBeneficiaria entidad = new EntidadBeneficiaria();
    entidad.setId(1L);
    entidad.setRazonSocial("Comedor Escobar Sonrisas");
    entidad.agregarNecesidad(necesidad);

    DonacionSegmentadaDto donacionDtoMock = mock(DonacionSegmentadaDto.class);
    NecesidadMaterialDto necesidadDtoMock = NecesidadMaterialDto.builder().id(99L).build();
    RankingNecesidadesDto expectedDto = mock(RankingNecesidadesDto.class);

    when(rankingRepository.findByDonacionIdOrderByIdAsc(donacionId)).thenReturn(List.of(ranking));
    when(entidadBeneficiariaRepository.findAll()).thenReturn(List.of(entidad));
    when(donacionEntranteRepository.findByDonacionSegmentadaId(donacionId))
        .thenReturn(Optional.empty());
    when(donacionMapper.donacionSegmentadaToDonacionSegmentadaDto(donacion, null, null))
        .thenReturn(donacionDtoMock);
    when(necesidadMapper.necesidadToNecesidadDto(necesidad, entidad, item))
        .thenReturn(necesidadDtoMock);
    when(rankingMapper.rankingNecesidadesToRankingNecesidadesDto(
        eq(ranking), eq(donacionDtoMock), anyList())).thenReturn(expectedDto);

    List<RankingNecesidadesDto> result = rankingService.getRankingsPorDonacion(donacionId);

    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(expectedDto, result.get(0));
  }

  @Test
  void getRankingsPorDonacion_CuandoNoExistenRankings_DevuelveListaVacia() {
    Long donacionId = 10L;

    when(rankingRepository.findByDonacionIdOrderByIdAsc(donacionId)).thenReturn(List.of());

    List<RankingNecesidadesDto> result = rankingService.getRankingsPorDonacion(donacionId);

    assertNotNull(result);
    assertTrue(result.isEmpty());
  }

  @Test
  void asignarDonacionANecesidad_CuandoExisteDonacionYNecesidad_AsignaCorrectamente() {
    Long donacionId = 1L;
    Long necesidadId = 2L;

    DonacionSegmentada donacionMock = mock(DonacionSegmentada.class);
    when(donacionMock.getTipoEstado()).thenReturn(TipoEstadoDonacion.EN_DEPOSITO);

    NecesidadMaterial necesidadMock = mock(NecesidadMaterial.class);
    when(necesidadMock.estaCerrada()).thenReturn(false);

    EntidadBeneficiaria entidadMock = mock(EntidadBeneficiaria.class);
    DonacionSegmentadaDto donacionDtoMock = mock(DonacionSegmentadaDto.class);

    when(donacionSegmentadaRepository.findById(donacionId)).thenReturn(Optional.of(donacionMock));
    when(necesidadMaterialRepository.findById(necesidadId)).thenReturn(Optional.of(necesidadMock));
    when(entidadBeneficiariaRepository.findByNecesidadId(necesidadId))
        .thenReturn(Optional.of(entidadMock));
    when(entidadMock.getId()).thenReturn(5L);
    when(donacionService.changeDonacionState(eq(donacionId), any())).thenReturn(donacionDtoMock);

    DonacionSegmentadaDto resultado =
        rankingService.asignarDonacionANecesidad(donacionId, necesidadId);

    assertNotNull(resultado);
    assertEquals(donacionDtoMock, resultado);
    verify(necesidadMock, times(1)).asignarDonacion(donacionMock);
    verify(necesidadMaterialRepository, times(1)).save(necesidadMock);
    verify(donacionMock).setNecesidadMaterial(necesidadMock);
    verify(donacionSegmentadaRepository).save(donacionMock);
    verify(donacionService, times(1)).changeDonacionState(eq(donacionId), any());
    verify(rankingRepository).deleteByDonacionId(donacionId);
  }

  @Test
  @DisplayName("Failing Path: impide asignar una donación que no está EN_DEPOSITO")
  void asignarDonacionANecesidad_DonacionNoEnDeposito_ThrowsInvalidTransition() {
    DonacionSegmentada donacionMock = mock(DonacionSegmentada.class);
    when(donacionMock.getTipoEstado()).thenReturn(TipoEstadoDonacion.ASIGNACION_REALIZADA);
    when(donacionSegmentadaRepository.findById(1L)).thenReturn(Optional.of(donacionMock));

    assertThrows(
        InvalidTransitionException.class,
        () -> rankingService.asignarDonacionANecesidad(1L, 2L));
    verify(necesidadMaterialRepository, never()).save(any());
  }

  @Test
  @DisplayName("Failing Path: impide asignar cuando la subcategoría difiere o la necesidad cerró")
  void asignarDonacionANecesidad_SubcategoriaDistintaOCerrada_ThrowsInvalidTransition() {
    DonacionSegmentada donacionMock = mock(DonacionSegmentada.class);
    when(donacionMock.getTipoEstado()).thenReturn(TipoEstadoDonacion.EN_DEPOSITO);
    when(donacionMock.getSubcategoria()).thenReturn(new Subcategoria("Sillas", null, 30L));

    NecesidadMaterial necesidadOtroRubro = new NecesidadMaterial();
    necesidadOtroRubro.setId(2L);
    necesidadOtroRubro.setSubcategoria(new Subcategoria("Fideos", null, 10L));

    when(donacionSegmentadaRepository.findById(1L)).thenReturn(Optional.of(donacionMock));
    when(necesidadMaterialRepository.findById(2L)).thenReturn(Optional.of(necesidadOtroRubro));

    assertThrows(
        InvalidTransitionException.class,
        () -> rankingService.asignarDonacionANecesidad(1L, 2L));

    NecesidadMaterial necesidadCerrada = new NecesidadMaterial();
    necesidadCerrada.setId(3L);
    necesidadCerrada.setSubcategoria(new Subcategoria("Sillas", null, 30L));
    necesidadCerrada.setEsRecurrente(false);
    necesidadCerrada.setCantidadSolicitada(10);
    necesidadCerrada.setCantidadRecibida(10);
    when(necesidadMaterialRepository.findById(3L)).thenReturn(Optional.of(necesidadCerrada));

    assertThrows(
        InvalidTransitionException.class,
        () -> rankingService.asignarDonacionANecesidad(1L, 3L));
  }

  @Test
  void asignarDonacionANecesidad_CuandoNoExisteDonacion_ThrowsException() {
    when(donacionSegmentadaRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(
        RuntimeException.class,
        () -> rankingService.asignarDonacionANecesidad(1L, 2L));
  }

  @Test
  void asignarDonacionANecesidad_CuandoNoExisteNecesidad_ThrowsException() {
    DonacionSegmentada donacionMock = mock(DonacionSegmentada.class);
    when(donacionMock.getTipoEstado()).thenReturn(TipoEstadoDonacion.EN_DEPOSITO);

    when(donacionSegmentadaRepository.findById(1L)).thenReturn(Optional.of(donacionMock));
    when(necesidadMaterialRepository.findById(2L)).thenReturn(Optional.empty());

    assertThrows(
        RuntimeException.class,
        () -> rankingService.asignarDonacionANecesidad(1L, 2L));
    verify(donacionService, never()).changeDonacionState(any(), isNull());
  }
}
