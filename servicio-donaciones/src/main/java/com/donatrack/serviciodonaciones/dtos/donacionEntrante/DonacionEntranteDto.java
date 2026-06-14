package com.donatrack.serviciodonaciones.dtos.donacionEntrante;

import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.bienes.BienDto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record DonacionEntranteDto(Long id, LocalDate fechaIngreso, DonanteDto donante, String descripcion,
                                  List<BienDto> bienes)
{
  public DonacionEntranteDto
  {
    bienes = bienes != null ? new ArrayList<>(bienes) : null;
  }

  @Override
  public List<BienDto> bienes()
  {
    return bienes != null ? Collections.unmodifiableList(bienes) : null;
  }
}