package com.donatrack.serviciodonaciones.dtos.donacionEntrante;

import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record DonacionEntranteDto(Long id, LocalDate fechaIngreso, DonanteDto donante, String descripcion,
                                  List<DonacionSegmentadaDto> donacionesSegmentadas)
{
  public DonacionEntranteDto
  {
    donacionesSegmentadas = donacionesSegmentadas != null ? new ArrayList<>(donacionesSegmentadas) : null;
  }

  @Override
  public List<DonacionSegmentadaDto> donacionesSegmentadas()
  {
    return donacionesSegmentadas != null ? Collections.unmodifiableList(donacionesSegmentadas) : null;
  }
}