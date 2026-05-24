package com.donatrack.serviciodonaciones.services.implem;

import com.donatrack.serviciodonaciones.domain.contacto.GestorContactos;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.dtos.categorias.CategoriaDto;
import com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaDto;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaRequestDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EntidadBeneficiariaService {

    private final EntidadBeneficiariaRepository repository;

    public EntidadBeneficiariaDto crear(EntidadBeneficiariaRequestDto dto) {
        EntidadBeneficiaria entidad = new EntidadBeneficiaria(
                dto.razonSocial(),
                dto.direccion(),
                new GestorContactos()
        );
        entidad.setNecesidades(new ArrayList<>());
        EntidadBeneficiaria saved = repository.save(entidad);
        return toDto(saved);
    }

    public EntidadBeneficiariaDto getById(Long id) {
        EntidadBeneficiaria entidad = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Entidad no encontrada"));
        return toDto(entidad);
    }

    public List<EntidadBeneficiariaDto> getAll() {
        return repository.getAllEntidades().stream()
                .map(this::toDto)
                .toList();
    }

    public EntidadBeneficiariaDto update(Long id, EntidadBeneficiariaRequestDto dto) {
        EntidadBeneficiaria entidad = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Entidad no encontrada"));

        entidad.setRazonSocial(dto.razonSocial());
        entidad.setDireccion(dto.direccion());

        EntidadBeneficiaria updated = repository.save(entidad);
        return toDto(updated);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    private EntidadBeneficiariaDto toDto(EntidadBeneficiaria entidad) {
        List<NecesidadMaterialDto> necesidadesDto = (entidad.getNecesidades() == null) ? List.of() :
                entidad.getNecesidades().stream()
                        .map(necesidad -> new NecesidadMaterialDto(
                                necesidad.getId(),
                                necesidad.getDescripcion(),
                                (new SubcategoriaDto(
                                        necesidad.getId(),
                                        necesidad.getDescripcion(),
                                        (new CategoriaDto(necesidad.getSubcategoria().getCategoria().getNombre())
                                        ))),
                                necesidad.getCantidadRecibida(),
                                necesidad.isEsRecurrente(),
                                necesidad.isEsUrgente()
                        )).toList();

        return EntidadBeneficiariaDto.builder().
                id(entidad.getId())
                .razonSocial(entidad.getRazonSocial())
                .direccion(entidad.getDireccion())
                .necesidades(necesidadesDto)
                .build();
    }
}