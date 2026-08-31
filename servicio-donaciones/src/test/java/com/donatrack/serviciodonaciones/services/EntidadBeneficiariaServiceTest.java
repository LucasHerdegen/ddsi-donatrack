package com.donatrack.serviciodonaciones.services;

import com.donatrack.serviciodonaciones.domain.donantes.Ubicacion;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.dtos.donantes.UbicacionDto;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaDto;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaRequestDto;
import com.donatrack.serviciodonaciones.mappers.EntidadBeneficiariaMapper;
import com.donatrack.serviciodonaciones.mappers.UbicacionMapper;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import com.donatrack.serviciodonaciones.services.implem.EntidadBeneficiariaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EntidadBeneficiariaServiceTest {

    @Mock
    private EntidadBeneficiariaRepository repository;

    @Mock
    private EntidadBeneficiariaMapper mapper;

    @Mock
    private UbicacionMapper ubicacionMapper;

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
}
