package com.donatrack.serviciodonaciones.dtos;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record DonacionEntranteDto(Long id, LocalDate fechaIngreso, DonanteDto donante, String descripcion,
                                  List<Bien> bienes)
{
  public DonacionEntranteDto
  {
    bienes = bienes != null ? new ArrayList<>(bienes) : null;
  }

  @Override
  public List<Bien> bienes()
  {
    return bienes != null ? Collections.unmodifiableList(bienes) : null;
  }
}