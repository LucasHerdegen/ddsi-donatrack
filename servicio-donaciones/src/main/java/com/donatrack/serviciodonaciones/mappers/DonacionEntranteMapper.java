package com.donatrack.serviciodonaciones.mappers;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.dtos.BienDto;
import com.donatrack.serviciodonaciones.dtos.DonacionEntranteDto;
import com.donatrack.serviciodonaciones.dtos.DonacionEntrantePostDto;
import com.donatrack.serviciodonaciones.dtos.DonanteDto;
import com.donatrack.serviciodonaciones.exceptions.DonacionNullException;
import com.donatrack.serviciodonaciones.exceptions.DonanteNullException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DonacionEntranteMapper
{
  public DonacionEntrante donacionEntrantePostDtoToDonacionEntrante(DonacionEntrantePostDto dto, Donante donante,
                                                                    List<Bien> bienes)
  {
    if (donante == null)
      throw new DonanteNullException("The Donante was not found");

    return new DonacionEntrante(donante, dto.getDescripcion(), bienes);
  }

  public DonacionEntranteDto donacionEntranteToDonacionEntranteDto(DonacionEntrante donacionEntrante,
                                                                   DonanteDto donanteDto, List<BienDto> bienes)
  {
    if (donacionEntrante == null)
      throw new DonacionNullException("The Donacion was not found");

    return new DonacionEntranteDto(donacionEntrante.getId(), donacionEntrante.getFechaIngreso(), donanteDto,
        donacionEntrante.getDescripcion(), bienes);
  }
}
