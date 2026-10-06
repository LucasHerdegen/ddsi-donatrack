package com.donatrack.serviciodonaciones.mappers;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonantePostDto;
import com.donatrack.serviciodonaciones.dtos.donantes.TipoDonante;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DonanteMapper
{
  private final UbicacionMapper ubicacionMapper;

  public DonanteDto donanteToDonanteDto(Donante donante)
  {
    if (donante == null) return null;
    return DonanteDto.builder()
        .id(donante.getId())
        .nombre(donante.getNombre())
        .apellido(donante.getApellido())
        .fechaNacimiento(donante.getFechaNacimiento() != null ? donante.getFechaNacimiento().atStartOfDay() : null)
        .documento(donante.getDocumento())
        .genero(donante.getGenero())
        .ubicacion(ubicacionMapper.ubicacionToUbicacionDto(donante.getUbicacion()))
        .razonSocial(donante.getRazonSocial())
        .rubro(donante.getRubro())
        .tipoDonante(donante.getTipoDonante() != null ? TipoDonante.valueOf(donante.getTipoDonante().name()) : null)
        .build();
  }

  public Donante donantePostDtoToDonante(Long id, DonantePostDto dto)
  {
    if (dto == null) return null;
    return Donante.builder()
        .nombre(dto.nombre())
        .apellido(dto.apellido())
        .fechaNacimiento(dto.fechaNacimiento() != null ? dto.fechaNacimiento().toLocalDate() : null)
        .documento(dto.documento() != null ? dto.documento() : 0L)
        .genero(dto.genero())
        .ubicacion(ubicacionMapper.ubicacionDtoToUbicacion(dto.ubicacion()))
        .razonSocial(dto.razonSocial())
        .rubro(dto.rubro())
        .tipoDonante(dto.tipoDonante() != null ? com.donatrack.serviciodonaciones.domain.donantes.TipoDonante.valueOf(
            dto.tipoDonante().name()) : null)
        .id(id)
        .build();
  }
}
