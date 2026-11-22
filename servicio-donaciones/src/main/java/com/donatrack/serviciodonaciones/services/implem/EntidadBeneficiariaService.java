package com.donatrack.serviciodonaciones.services.implem;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.DonacionesAsignadasDto;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaDto;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaRequestDto;
import com.donatrack.serviciodonaciones.exceptions.EntidadBeneficiariaNullException;
import com.donatrack.serviciodonaciones.mappers.EntidadBeneficiariaMapper;
import com.donatrack.serviciodonaciones.mappers.UbicacionMapper;
import com.donatrack.serviciodonaciones.repositories.DonacionEntranteRepository;
import com.donatrack.serviciodonaciones.repositories.DonacionSegmentadaRepository;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EntidadBeneficiariaService {

  private final EntidadBeneficiariaRepository repository;
  private final EntidadBeneficiariaMapper mapper;
  private final UbicacionMapper ubicacionMapper;
  private final DonacionSegmentadaRepository donacionSegmentadaRepository;
  private final DonacionEntranteRepository donacionEntranteRepository;

  public EntidadBeneficiariaDto crear(EntidadBeneficiariaRequestDto dto) {
    return crear(dto, null);
  }

  public EntidadBeneficiariaDto crear(EntidadBeneficiariaRequestDto dto, Long usuarioId) {
    EntidadBeneficiaria entidad = new EntidadBeneficiaria(
        dto.razonSocial(),
        ubicacionMapper.ubicacionDtoToUbicacion(dto.ubicacion()));
    Long id = dto.id();
    if (id == null) {
      Long maxId = repository.findMaxId();
      id = (maxId != null ? maxId : 0L) + 1L;
    }
    entidad.setId(id);
    Long usuarioEfectivo = usuarioId != null
        ? usuarioId
        : (dto.usuarioId() != null ? dto.usuarioId() : dto.id());
    entidad.setUsuarioId(usuarioEfectivo);
    entidad.setNecesidades(new ArrayList<>());
    EntidadBeneficiaria saved = repository.save(entidad);
    return mapper.entidadToEntidadDto(saved);
  }

  @Transactional(readOnly = true)
  public EntidadBeneficiariaDto getById(Long id) {
    EntidadBeneficiaria entidad = repository.findById(id)
        .orElseThrow(() -> new EntidadBeneficiariaNullException("Entidad no encontrada"));
    return mapper.entidadToEntidadDto(entidad);
  }

  @Transactional(readOnly = true)
  public Optional<EntidadBeneficiariaDto> getByUsuarioId(Long usuarioId) {
    if (usuarioId == null) {
      return Optional.empty();
    }
    return repository.findByUsuarioId(usuarioId)
        .or(() -> repository.findById(usuarioId)
            .filter(e -> e.getUsuarioId() == null
                || Objects.equals(e.getUsuarioId(), usuarioId)))
        .map(mapper::entidadToEntidadDto);
  }

  @Transactional(readOnly = true)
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
        .orElseThrow(() -> new EntidadBeneficiariaNullException("Entidad no encontrada"));

    entidad.setRazonSocial(dto.razonSocial());
    entidad.setUbicacion(ubicacionMapper.ubicacionDtoToUbicacion(dto.ubicacion()));

    EntidadBeneficiaria updated = repository.save(entidad);
    return mapper.entidadToEntidadDto(updated);
  }

  public void delete(Long id) {
    repository.deleteById(id);
  }

  @Transactional(readOnly = true)
  public List<DonacionesAsignadasDto> getDonacionesAsignadas(
      Long idEntidad,
      Integer page,
      Integer size) {
    if (!repository.existsById(idEntidad)) {
      throw new EntidadBeneficiariaNullException("Entidad no encontrada");
    }

    List<DonacionSegmentada> donaciones =
        donacionSegmentadaRepository.findByEntidadBeneficiariaId(idEntidad);
    if (donaciones == null || donaciones.isEmpty()) {
      return Collections.emptyList();
    }

    List<DonacionesAsignadasDto> dtos = new ArrayList<>(donaciones.stream()
        .map(ds -> {
          String descripcion = donacionEntranteRepository
              .findByDonacionSegmentadaId(ds.getId())
              .map(DonacionEntrante::getDescripcion)
              .orElse(null);
          if (descripcion == null || descripcion.trim().isEmpty()) {
            descripcion = ds.getSubcategoria() != null
                ? ds.getSubcategoria().getNombre()
                : "Donación #" + ds.getId();
          }

          return DonacionesAsignadasDto.builder()
              .id(ds.getId())
              .descripcion(descripcion)
              .estado(ds.getTipoEstado() != null ? ds.getTipoEstado().name() : null)
              .fechaIngreso(ds.getFechaIngreso())
              .cantidadItems(ds.cantidad())
              .build();
        })
        .toList());

    if (size != null && size > 0) {
      int pageIndex = (page != null && page > 0) ? page - 1 : 0;
      int fromIndex = pageIndex * size;
      if (fromIndex >= dtos.size()) {
        return Collections.emptyList();
      }
      int toIndex = Math.min(fromIndex + size, dtos.size());
      return dtos.subList(fromIndex, toIndex);
    }

    return dtos;
  }
}
