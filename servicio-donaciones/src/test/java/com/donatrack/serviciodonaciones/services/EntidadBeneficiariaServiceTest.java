package com.donatrack.serviciodonaciones.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.domain.donantes.Ubicacion;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.PeriodicidadNecesidad;
import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import com.donatrack.serviciodonaciones.dtos.donantes.UbicacionDto;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.DonacionesAsignadasDto;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaDto;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaRequestDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.donatrack.serviciodonaciones.mappers.EntidadBeneficiariaMapper;
import com.donatrack.serviciodonaciones.mappers.UbicacionMapper;
import com.donatrack.serviciodonaciones.repositories.DonacionEntranteRepository;
import com.donatrack.serviciodonaciones.repositories.DonacionSegmentadaRepository;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import com.donatrack.serviciodonaciones.services.implem.EntidadBeneficiariaService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class EntidadBeneficiariaServiceTest {

    @Mock
    private EntidadBeneficiariaRepository repository;

    @Mock
    private EntidadBeneficiariaMapper mapper;

    @Mock
    private UbicacionMapper ubicacionMapper;

    @Mock
    private DonacionSegmentadaRepository donacionSegmentadaRepository;

    @Mock
    private DonacionEntranteRepository donacionEntranteRepository;

    @InjectMocks
    private EntidadBeneficiariaService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCrearEntidadExitosamente() {
        UbicacionDto ubicacionDto = new UbicacionDto(-34.0, -58.0, "Barrio");
        Ubicacion ubicacion = new Ubicacion(-34.0, -58.0, "Barrio", "");
        EntidadBeneficiariaRequestDto request = new EntidadBeneficiariaRequestDto("ONG Test", ubicacionDto);
        EntidadBeneficiaria entidadGuardada = new EntidadBeneficiaria("ONG Test", ubicacion);
        entidadGuardada.setNecesidades(new ArrayList<>());
        entidadGuardada.setId(1L);

        EntidadBeneficiariaDto dtoEsperado = EntidadBeneficiariaDto.builder()
                .id(1L)
                .razonSocial("ONG Test")
                .ubicacion(ubicacionDto)
                .build();

        when(ubicacionMapper.ubicacionDtoToUbicacion(any())).thenReturn(ubicacion);
        when(repository.save(any(EntidadBeneficiaria.class))).thenReturn(entidadGuardada);
        when(mapper.entidadToEntidadDto(any())).thenReturn(dtoEsperado);

        EntidadBeneficiariaDto resultado = service.crear(request);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("ONG Test", resultado.getRazonSocial());
        verify(repository, times(1)).save(any(EntidadBeneficiaria.class));
    }

    @Test
    void testGetByIdEntidadNoEncontradaLanzaException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.getById(99L));
        verify(repository, times(1)).findById(99L);
    }

    @Test
    void testGetDonacionesAsignadasExitosamente() {
        Long entidadId = 1L;
        when(repository.existsById(entidadId)).thenReturn(true);

        Subcategoria subcategoria = new Subcategoria("Ropa", null, 1L);
        Bien bien = new Bien(1L, "Remera", null, "unidades", 5, subcategoria, false, true, null);
        DonacionSegmentada ds = new DonacionSegmentada(LocalDate.now(), List.of(bien), subcategoria, 10L);
        ds.setTipoEstado(TipoEstadoDonacion.ENTREGA_FALLIDA);
        ds.setJustificacion("Sede cerrada");

        when(donacionSegmentadaRepository.findByEntidadBeneficiariaId(entidadId)).thenReturn(List.of(ds));
        when(donacionEntranteRepository.findByDonacionSegmentadaId(10L)).thenReturn(Optional.empty());

        List<DonacionesAsignadasDto> resultado = service.getDonacionesAsignadas(entidadId, null, null);

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals(10L, resultado.get(0).id());
        assertEquals("ENTREGA_FALLIDA", resultado.get(0).estado());
        assertEquals(5, resultado.get(0).cantidadItems());
        assertEquals("Ropa", resultado.get(0).descripcion());
        assertEquals("Sede cerrada", resultado.get(0).justificacion());
    }

    @Test
    void testGetDonacionesAsignadasEntidadNoExisteLanzaException() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> service.getDonacionesAsignadas(99L, null, null));
    }

    @Test
    void testGetByIdRenuevaRecurrenteVencidaYEnriqueceEnCamino() {
        EntidadBeneficiaria entidad = new EntidadBeneficiaria("Comedor", null);
        entidad.setId(17L);
        NecesidadMaterial vencida = new NecesidadMaterial();
        vencida.setId(5L);
        vencida.setEsRecurrente(true);
        vencida.setPeriodicidad(PeriodicidadNecesidad.SEMANAL);
        vencida.setCantidadSolicitada(40);
        vencida.setCantidadRecibida(40);
        vencida.setFechaInicioPeriodo(LocalDate.now().minusDays(10));
        vencida.setFechaFinPeriodo(LocalDate.now().minusDays(3));
        entidad.setNecesidades(new ArrayList<>(List.of(vencida)));

        NecesidadMaterialDto necDto = NecesidadMaterialDto.builder()
                .id(5L)
                .cantidadSolicitada(40)
                .cantidadRecibida(0)
                .esRecurrente(true)
                .build();
        EntidadBeneficiariaDto baseDto = EntidadBeneficiariaDto.builder()
                .id(17L)
                .razonSocial("Comedor")
                .necesidades(List.of(necDto))
                .build();

        when(repository.findById(17L)).thenReturn(Optional.of(entidad));
        when(mapper.entidadToEntidadDto(entidad)).thenReturn(baseDto);
        when(donacionSegmentadaRepository.sumarCantidadesComprometidasPorNecesidades(any(), any()))
                .thenReturn(List.<Object[]>of(new Object[] {5L, 20L}));

        EntidadBeneficiariaDto resultado = service.getById(17L);

        assertEquals(0, vencida.getCantidadRecibida());
        assertEquals(1, vencida.getPeriodosRenovados());
        assertEquals(20, resultado.getNecesidades().getFirst().cantidadEnCamino());
    }
}
