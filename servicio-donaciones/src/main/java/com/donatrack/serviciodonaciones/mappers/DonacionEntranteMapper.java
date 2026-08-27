package com.donatrack.serviciodonaciones.mappers;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntranteDto;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntrantePostDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DonacionEntranteMapper
{
  private final DonanteMapper donanteMapper;
  private final DonacionSegmentadaMapper donacionSegmentadaMapper;

  public DonacionEntrante donacionEntrantePostDtoToDonacionEntrante(DonacionEntrantePostDto dto, Donante donante)
  {
    return new DonacionEntrante(donante, dto.getDescripcion(), null);
  }

  public DonacionEntranteDto donacionEntranteToDonacionEntranteDto(DonacionEntrante donacionEntrante)
  {
    DonanteDto donanteDto = donanteMapper.donanteToDonanteDto(donacionEntrante.getDonante());
    
    List<DonacionSegmentadaDto> segmentadas = donacionEntrante.getDonacionesSegmentadas() != null 
        ? donacionEntrante.getDonacionesSegmentadas().stream()
            .map(s -> donacionSegmentadaMapper.donacionSegmentadaToDonacionSegmentadaDto(s, donanteDto, donacionEntrante.getDescripcion()))
            .toList()
        : null;

    return new DonacionEntranteDto(donacionEntrante.getId(), donacionEntrante.getFechaIngreso(), donanteDto,
        donacionEntrante.getDescripcion(), segmentadas);
  }
}
