package com.donatrack.serviciodonaciones.services;

import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.domain.donantes.Ubicacion;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialQueryDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialRequestDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.SubcategoriaRefDto;
import com.donatrack.serviciodonaciones.mappers.NecesidadMapper;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import com.donatrack.serviciodonaciones.repositories.NecesidadMaterialRepository;
import com.donatrack.serviciodonaciones.repositories.SubcategoriaRepository;
import com.donatrack.serviciodonaciones.services.implem.NecesidadMaterialServiceImplem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class NecesidadMaterialServiceTest {

    @Mock
    private EntidadBeneficiariaRepository entidadBeneficiariaRepository;

    @Mock
    private NecesidadMaterialRepository necesidadMaterialRepository;

    @Mock
    private SubcategoriaRepository subcategoriaRepository;

    @Mock
    private NecesidadMapper necesidadMapper;

    @InjectMocks
    private NecesidadMaterialServiceImplem service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRegistrarNecesidadExitosamente() {
        EntidadBeneficiaria entidad = new EntidadBeneficiaria("ONG Test", new Ubicacion(-34.0, -58.0, "Barrio", ""));
        entidad.setId(1L);
        entidad.setNecesidades(new ArrayList<>());

        Subcategoria subcategoria = new Subcategoria("Alimentos no perecederos", null, 10L);

        NecesidadMaterialRequestDto request = new NecesidadMaterialRequestDto(
                null,
                "Arroz y fideos",
                null,
                new SubcategoriaRefDto(10L, "Alimentos no perecederos"),
                50,
                0,
                true,
                false,
                null
        );

        NecesidadMaterialDto dtoEsperado = NecesidadMaterialDto.builder()
                .id(5L)
                .descripcion("Arroz y fideos")
                .cantidadSolicitada(50)
                .cantidadRecibida(0)
                .esRecurrente(false)
                .esUrgente(true)
                .build();

        when(entidadBeneficiariaRepository.findById(1L)).thenReturn(Optional.of(entidad));
        when(subcategoriaRepository.findById(10L)).thenReturn(Optional.of(subcategoria));
        when(entidadBeneficiariaRepository.save(any(EntidadBeneficiaria.class))).thenReturn(entidad);
        when(necesidadMapper.necesidadToNecesidadDto(any(NecesidadMaterial.class))).thenReturn(dtoEsperado);

        NecesidadMaterialDto resultado = service.registrarNecesidad(1L, request);

        assertNotNull(resultado);
        assertEquals(5L, resultado.id());
        assertEquals(50, resultado.cantidadSolicitada());
        assertEquals("Arroz y fideos", resultado.descripcion());
        assertEquals(1, entidad.getNecesidades().size());
        verify(entidadBeneficiariaRepository, times(1)).save(entidad);
    }

    @Test
    void testRegistrarNecesidadEntidadNoEncontradaLanzaException() {
        NecesidadMaterialRequestDto request = new NecesidadMaterialRequestDto(
                null,
                "Arroz y fideos",
                null,
                null,
                50,
                0,
                false,
                false,
                null
        );

        when(entidadBeneficiariaRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.registrarNecesidad(999L, request));
        verify(entidadBeneficiariaRepository, times(1)).findById(999L);
    }

    @Test
    void testGetNecesidadesPorEntidad_SinFiltros_RetornaTodas() {
        EntidadBeneficiaria entidad = new EntidadBeneficiaria("ONG Test", new Ubicacion(-34.0, -58.0, "Barrio", ""));
        entidad.setId(1L);

        NecesidadMaterial n1 = new NecesidadMaterial();
        n1.setId(10L);
        n1.setDescripcion("Leche");
        n1.setCantidadSolicitada(20);

        NecesidadMaterial n2 = new NecesidadMaterial();
        n2.setId(11L);
        n2.setDescripcion("Arroz");
        n2.setCantidadSolicitada(30);

        List<NecesidadMaterial> lista = new ArrayList<>(List.of(n1, n2));
        entidad.setNecesidades(lista);

        NecesidadMaterialDto dto1 = NecesidadMaterialDto.builder().id(10L).descripcion("Leche").build();
        NecesidadMaterialDto dto2 = NecesidadMaterialDto.builder().id(11L).descripcion("Arroz").build();

        when(entidadBeneficiariaRepository.findById(1L)).thenReturn(Optional.of(entidad));
        when(necesidadMapper.necesidadToNecesidadDto(n1)).thenReturn(dto1);
        when(necesidadMapper.necesidadToNecesidadDto(n2)).thenReturn(dto2);

        List<NecesidadMaterialDto> resultado = service.getNecesidadesPorEntidad(1L, null);

        assertEquals(2, resultado.size());
        assertEquals("Leche", resultado.get(0).descripcion());
        assertEquals("Arroz", resultado.get(1).descripcion());
    }

    @Test
    void testGetNecesidadesPorEntidad_ConPaginacion_RetornaSublista() {
        EntidadBeneficiaria entidad = new EntidadBeneficiaria("ONG Test", new Ubicacion(-34.0, -58.0, "Barrio", ""));
        entidad.setId(1L);

        NecesidadMaterial n1 = new NecesidadMaterial();
        n1.setId(10L);
        n1.setDescripcion("Leche");

        NecesidadMaterial n2 = new NecesidadMaterial();
        n2.setId(11L);
        n2.setDescripcion("Arroz");

        NecesidadMaterial n3 = new NecesidadMaterial();
        n3.setId(12L);
        n3.setDescripcion("Azucar");

        entidad.setNecesidades(new ArrayList<>(List.of(n1, n2, n3)));

        NecesidadMaterialDto dto2 = NecesidadMaterialDto.builder().id(11L).descripcion("Arroz").build();

        when(entidadBeneficiariaRepository.findById(1L)).thenReturn(Optional.of(entidad));
        when(necesidadMapper.necesidadToNecesidadDto(n2)).thenReturn(dto2);

        // Page 2 (1-based), size 1 -> returns item n2
        NecesidadMaterialQueryDto query = NecesidadMaterialQueryDto.builder()
                .page(2)
                .size(1)
                .build();

        List<NecesidadMaterialDto> resultado = service.getNecesidadesPorEntidad(1L, query);

        assertEquals(1, resultado.size());
        assertEquals("Arroz", resultado.get(0).descripcion());
    }

    @Test
    void testGetNecesidadesPorEntidad_ConFiltros_RetornaFiltradas() {
        EntidadBeneficiaria entidad = new EntidadBeneficiaria("ONG Test", new Ubicacion(-34.0, -58.0, "Barrio", ""));
        entidad.setId(1L);

        NecesidadMaterial n1 = new NecesidadMaterial();
        n1.setId(10L);
        n1.setDescripcion("Ropa de abrigo");
        n1.setEsUrgente(true);

        NecesidadMaterial n2 = new NecesidadMaterial();
        n2.setId(11L);
        n2.setDescripcion("Juguetes");
        n2.setEsUrgente(false);

        entidad.setNecesidades(new ArrayList<>(List.of(n1, n2)));

        NecesidadMaterialDto dto1 = NecesidadMaterialDto.builder().id(10L).descripcion("Ropa de abrigo").esUrgente(true).build();

        when(entidadBeneficiariaRepository.findById(1L)).thenReturn(Optional.of(entidad));
        when(necesidadMapper.necesidadToNecesidadDto(n1)).thenReturn(dto1);

        NecesidadMaterialQueryDto query = NecesidadMaterialQueryDto.builder()
                .descripcion("ropa")
                .esUrgente(true)
                .build();

        List<NecesidadMaterialDto> resultado = service.getNecesidadesPorEntidad(1L, query);

        assertEquals(1, resultado.size());
        assertEquals("Ropa de abrigo", resultado.get(0).descripcion());
    }

    @Test
    void testGetNecesidadesPorEntidad_EntidadNoEncontrada_LanzaException() {
        when(entidadBeneficiariaRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.getNecesidadesPorEntidad(999L, null));
    }
}
