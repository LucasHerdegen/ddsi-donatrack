package com.donatrack.serviciodonaciones.services.implem;

import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialQueryDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialRequestDto;
import com.donatrack.serviciodonaciones.exceptions.EntidadBeneficiariaNullException;
import com.donatrack.serviciodonaciones.mappers.NecesidadMapper;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import com.donatrack.serviciodonaciones.repositories.NecesidadMaterialRepository;
import com.donatrack.serviciodonaciones.repositories.SubcategoriaRepository;
import com.donatrack.serviciodonaciones.services.NecesidadMaterialService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class NecesidadMaterialServiceImplem implements NecesidadMaterialService {

    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    private final SubcategoriaRepository subcategoriaRepository;
    private final NecesidadMaterialRepository necesidadMaterialRepository;
    private final NecesidadMapper necesidadMapper;

    @Override
    @Transactional
    public NecesidadMaterialDto registrarNecesidad(Long idEntidad, NecesidadMaterialRequestDto dto) {
        EntidadBeneficiaria entidad = entidadBeneficiariaRepository.findById(idEntidad)
                .orElseThrow(() -> new EntidadBeneficiariaNullException("La entidad beneficiaria no fue encontrada"));

        NecesidadMaterial necesidad = new NecesidadMaterial();
        String nombre = dto.getNombre() != null && !dto.getNombre().trim().isEmpty()
                ? dto.getNombre().trim()
                : null;
        String descripcion = dto.getDescripcion() != null && !dto.getDescripcion().trim().isEmpty()
                ? dto.getDescripcion().trim()
                : nombre;
        if (nombre == null) {
            nombre = descripcion;
        }
        necesidad.setNombre(nombre);
        necesidad.setDescripcion(descripcion);
        necesidad.setCantidadSolicitada(dto.getCantidadSolicitada());
        necesidad.setCantidadRecibida(dto.getCantidadRecibida());
        necesidad.setEsUrgente(dto.isEsUrgente());
        necesidad.setEsRecurrente(dto.isEsRecurrente());
        necesidad.setPeriodicidad(dto.getPeriodicidad());
        necesidad.setFecha(dto.getFecha() != null ? dto.getFecha() : LocalDate.now());
        necesidad.inicializarPeriodicidad();

        if (dto.getSubcategoria() != null) {
            Subcategoria subcategoria = null;
            if (dto.getSubcategoria().getId() != null) {
                subcategoria = subcategoriaRepository.findById(dto.getSubcategoria().getId()).orElse(null);
            }
            if (subcategoria == null && dto.getSubcategoria().getNombre() != null
                    && !dto.getSubcategoria().getNombre().isBlank()) {
                subcategoria = subcategoriaRepository.findByNombre(dto.getSubcategoria().getNombre().trim());
            }
            if (subcategoria == null) {
                throw new IllegalArgumentException("La subcategoría indicada no existe");
            }
            necesidad.setSubcategoria(subcategoria);
        }

        entidad.agregarNecesidad(necesidad);
        entidadBeneficiariaRepository.saveAndFlush(entidad);

        return necesidadMapper.necesidadToNecesidadDto(necesidad);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NecesidadMaterialDto> getNecesidadesPorEntidad(Long idEntidad, NecesidadMaterialQueryDto query) {
        EntidadBeneficiaria entidad = entidadBeneficiariaRepository.findById(idEntidad)
                .orElseThrow(() -> new EntidadBeneficiariaNullException("La entidad beneficiaria no fue encontrada"));

        List<NecesidadMaterial> necesidades = entidad.getNecesidades();
        if (necesidades == null || necesidades.isEmpty()) {
            return Collections.emptyList();
        }

        Stream<NecesidadMaterial> stream = necesidades.stream();

        if (query != null) {
            if (query.getId() != null) {
                stream = stream.filter(n -> query.getId().equals(n.getId()));
            }
            if (query.getDescripcion() != null && !query.getDescripcion().trim().isEmpty()) {
                String filterDesc = query.getDescripcion().trim().toLowerCase(java.util.Locale.ROOT);
                stream = stream.filter(n -> n.getDescripcion() != null && n.getDescripcion().toLowerCase(java.util.Locale.ROOT).contains(filterDesc));
            }
            if (query.getSubcategoriaId() != null) {
                stream = stream.filter(n -> n.getSubcategoria() != null && query.getSubcategoriaId().equals(n.getSubcategoria().getId()));
            }
            if (query.getSubcategoriaNombre() != null && !query.getSubcategoriaNombre().trim().isEmpty()) {
                String filterSub = query.getSubcategoriaNombre().trim().toLowerCase(java.util.Locale.ROOT);
                stream = stream.filter(n -> n.getSubcategoria() != null && n.getSubcategoria().getNombre() != null && n.getSubcategoria().getNombre().toLowerCase(java.util.Locale.ROOT).contains(filterSub));
            }
            if (query.getCantidadSolicitada() != null) {
                stream = stream.filter(n -> n.getCantidadSolicitada() == query.getCantidadSolicitada());
            }
            if (query.getCantidadRecibida() != null) {
                stream = stream.filter(n -> n.getCantidadRecibida() == query.getCantidadRecibida());
            }
            if (query.getEsUrgente() != null) {
                stream = stream.filter(n -> n.isEsUrgente() == query.getEsUrgente());
            }
            if (query.getEsRecurrente() != null) {
                stream = stream.filter(n -> n.isEsRecurrente() == query.getEsRecurrente());
            }
        }

        List<NecesidadMaterial> filtered = new ArrayList<>(stream.toList());

        // Forzar la carga de las relaciones lazy (subcategoria y categoria) dentro del contexto transaccional
        for (NecesidadMaterial n : filtered) {
            if (n.getSubcategoria() != null) {
                n.getSubcategoria().getCategoria();
            }
        }

        if (query != null && query.getSize() != null && query.getSize() > 0) {
            int pageIndex = 0;
            if (query.getPage() != null && query.getPage() > 0) {
                pageIndex = query.getPage() - 1;
            } else if (query.getPage() != null && query.getPage() == 0) {
                pageIndex = 0;
            }
            int fromIndex = pageIndex * query.getSize();
            if (fromIndex >= filtered.size()) {
                return Collections.emptyList();
            }
            int toIndex = Math.min(fromIndex + query.getSize(), filtered.size());
            filtered = filtered.subList(fromIndex, toIndex);
        }

        return filtered.stream()
                .map(necesidadMapper::necesidadToNecesidadDto)
                .toList();
    }

    @Override
    @Transactional
    public void aumentarCantidadNecesidad(Long idEntidad, Long idNecesidad, int nuevaCantidad) {
        entidadBeneficiariaRepository.findById(idEntidad)
                .orElseThrow(() -> new EntidadBeneficiariaNullException("La entidad beneficiaria no fue encontrada"));

        NecesidadMaterial necesidad = necesidadMaterialRepository.findById(idNecesidad)
                .orElseThrow(() -> new RuntimeException("La necesidad con id " + idNecesidad + " no fue encontrada"));

        if (nuevaCantidad <= necesidad.getCantidadSolicitada()) {
            throw new IllegalArgumentException("La nueva cantidad debe ser mayor a la cantidad actual");
        }

        necesidad.setCantidadSolicitada(nuevaCantidad);
        necesidadMaterialRepository.save(necesidad);
    }
}
