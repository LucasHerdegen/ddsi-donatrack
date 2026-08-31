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

  public Donante donantePostDtoToDonante(DonantePostDto dto)
  {
    if (dto == null) return null;
    return Donante.builder()
        .nombre(dto.getNombre())
        .apellido(dto.getApellido())
        .fechaNacimiento(dto.getFechaNacimiento() != null ? dto.getFechaNacimiento().toLocalDate() : null)
        .documento(dto.getDocumento() != null ? dto.getDocumento() : 0L)
        .genero(dto.getGenero())
        .ubicacion(ubicacionMapper.ubicacionDtoToUbicacion(dto.getUbicacion()))
        .razonSocial(dto.getRazonSocial())
        .rubro(dto.getRubro())
        .tipoDonante(dto.getTipoDonante() != null ? com.donatrack.serviciodonaciones.domain.donantes.TipoDonante.valueOf(dto.getTipoDonante().name()) : null)
        .build();
  }
}
