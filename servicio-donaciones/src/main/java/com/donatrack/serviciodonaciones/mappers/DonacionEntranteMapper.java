package com.donatrack.serviciodonaciones.mappers;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.dtos.BienDto;
import com.donatrack.serviciodonaciones.dtos.DonacionEntranteDto;
import com.donatrack.serviciodonaciones.dtos.DonacionEntrantePostDto;
import com.donatrack.serviciodonaciones.dtos.DonanteDto;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DonacionEntranteMapper
{
  public DonacionEntrante donacionEntrantePostDtoToDonacionEntrante(DonacionEntrantePostDto dto, Donante donante,
                                                                    List<Bien> bienes)
  {
    return new DonacionEntrante(donante, dto.getDescripcion(), bienes);
  }

  public DonacionEntranteDto donacionEntranteToDonacionEntranteDto(DonacionEntrante donacionEntrante,
                                                                   DonanteDto donanteDto, List<BienDto> bienes)
  {
    return new DonacionEntranteDto(donacionEntrante.getId(), donacionEntrante.getFechaIngreso(), donanteDto,
        donacionEntrante.getDescripcion(), bienes);
  }
}
