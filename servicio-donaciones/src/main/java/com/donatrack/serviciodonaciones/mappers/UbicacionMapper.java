package com.donatrack.serviciodonaciones.mappers;

import com.donatrack.serviciodonaciones.domain.donantes.Ubicacion;
import com.donatrack.serviciodonaciones.dtos.donantes.UbicacionDto;
import org.springframework.stereotype.Component;

@Component
public class UbicacionMapper
{
  public UbicacionDto ubicacionToUbicacionDto(Ubicacion ubicacion)
  {
    if (ubicacion == null) return null;
    return UbicacionDto.builder()
        .latitud(ubicacion.getLatitud())
        .longitud(ubicacion.getLongitud())
        .barrio(ubicacion.getBarrio())
        .build();
  }

  public Ubicacion ubicacionDtoToUbicacion(UbicacionDto dto)
  {
    if (dto == null) return null;
    Ubicacion ubicacion = new Ubicacion();
    ubicacion.setLatitud(dto.getLatitud());
    ubicacion.setLongitud(dto.getLongitud());
    ubicacion.setBarrio(dto.getBarrio());
    return ubicacion;
  }
}
