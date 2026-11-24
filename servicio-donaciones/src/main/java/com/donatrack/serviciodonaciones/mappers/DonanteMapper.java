package com.donatrack.serviciodonaciones.mappers;

import static com.donatrack.serviciodonaciones.dtos.donantes.TipoDonante.desdeNombre;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.domain.donantes.TipoDonante;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonantePostDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DonanteMapper {

  private final UbicacionMapper ubicacionMapper;

  public DonanteDto donanteToDonanteDto(Donante donante) {
    if (donante == null) {
      return null;
    }
    return DonanteDto.builder()
        .id(donante.getId())
        .nombre(donante.getNombre())
        .apellido(donante.getApellido())
        .fechaNacimiento(
            donante.getFechaNacimiento() != null
                ? donante.getFechaNacimiento().atStartOfDay()
                : null)
        .documento(donante.getDocumento())
        .genero(donante.getGenero())
        .ubicacion(ubicacionMapper.ubicacionToUbicacionDto(donante.getUbicacion()))
        .razonSocial(donante.getRazonSocial())
        .rubro(donante.getRubro())
        .tipoDonante(
            donante.getTipoDonante() != null
                ? desdeNombre(donante.getTipoDonante().name())
                : null)
        .build();
  }

  public Donante donantePostDtoToDonante(Long id, DonantePostDto dto) {
    if (dto == null) {
      return null;
    }
    return Donante.builder()
        .nombre(dto.nombre())
        .apellido(dto.apellido())
        .fechaNacimiento(
            dto.fechaNacimiento() != null ? dto.fechaNacimiento().toLocalDate() : null)
        .documento(dto.documento())
        .genero(dto.genero())
        .ubicacion(ubicacionMapper.ubicacionDtoToUbicacion(dto.ubicacion()))
        .razonSocial(dto.razonSocial())
        .rubro(dto.rubro())
        .tipoDonante(
            dto.tipoDonante() != null ? TipoDonante.valueOf(dto.tipoDonante().name()) : null)
        .id(id)
        .build();
  }

  public void updateDonanteFromDto(DonantePostDto dto, Donante donante) {
    if (dto == null || donante == null) {
      return;
    }

    if (dto.nombre() != null) {
      donante.setNombre(dto.nombre());
    }
    if (dto.apellido() != null) {
      donante.setApellido(dto.apellido());
    }
    if (dto.fechaNacimiento() != null) {
      donante.setFechaNacimiento(dto.fechaNacimiento().toLocalDate());
    }
    if (dto.documento() != null) {
      donante.setDocumento(dto.documento());
    }
    if (dto.genero() != null) {
      donante.setGenero(dto.genero());
    }
    if (dto.ubicacion() != null) {
      donante.setUbicacion(ubicacionMapper.ubicacionDtoToUbicacion(dto.ubicacion()));
    }
    if (dto.razonSocial() != null) {
      donante.setRazonSocial(dto.razonSocial());
    }
    if (dto.rubro() != null) {
      donante.setRubro(dto.rubro());
    }
    if (dto.tipoDonante() != null) {
      donante.setTipoDonante(TipoDonante.valueOf(dto.tipoDonante().name()));
    }
  }
}
