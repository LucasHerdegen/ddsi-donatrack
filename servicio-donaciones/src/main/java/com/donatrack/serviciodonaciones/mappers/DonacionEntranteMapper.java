package com.donatrack.serviciodonaciones.mappers;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.dtos.bienes.BienDto;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntranteDto;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntrantePostDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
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
