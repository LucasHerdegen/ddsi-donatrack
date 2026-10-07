package com.donatrack.serviciodonaciones.services.implem;

import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaDto;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaRequestDto;
import com.donatrack.serviciodonaciones.mappers.EntidadBeneficiariaMapper;
import com.donatrack.serviciodonaciones.mappers.UbicacionMapper;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EntidadBeneficiariaService {

    private final EntidadBeneficiariaRepository repository;
    private final EntidadBeneficiariaMapper mapper;
    private final UbicacionMapper ubicacionMapper;

    public EntidadBeneficiariaDto crear(EntidadBeneficiariaRequestDto dto) {
        EntidadBeneficiaria entidad = new EntidadBeneficiaria(
                dto.razonSocial(),
                ubicacionMapper.ubicacionDtoToUbicacion(dto.ubicacion())
        );
        entidad.setNecesidades(new ArrayList<>());
        EntidadBeneficiaria saved = repository.save(entidad);
        return mapper.entidadToEntidadDto(saved);
    }

    public EntidadBeneficiariaDto getById(Long id) {
        EntidadBeneficiaria entidad = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Entidad no encontrada"));
        return mapper.entidadToEntidadDto(entidad);
    }

    public List<EntidadBeneficiariaDto> getAll(String razonSocial) {
        List<EntidadBeneficiaria> entidades;

        if (razonSocial != null && !razonSocial.trim().isEmpty()) {
            entidades = repository.buscarPorFiltros(razonSocial);
        } else {
            entidades = repository.findAll();
        }

        return entidades.stream()
            .map(mapper::entidadToEntidadDto)
            .toList();
    }

    public EntidadBeneficiariaDto update(Long id, EntidadBeneficiariaRequestDto dto) {
        EntidadBeneficiaria entidad = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Entidad no encontrada"));

        entidad.setRazonSocial(dto.razonSocial());
        entidad.setUbicacion(ubicacionMapper.ubicacionDtoToUbicacion(dto.ubicacion()));

        EntidadBeneficiaria updated = repository.save(entidad);
        return mapper.entidadToEntidadDto(updated);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}