package com.donatrack.serviciodonaciones.services;

import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonantePostDto;

import java.util.List;

public interface DonanteService
{
  DonanteDto getDonante(Long id);

  List<DonanteDto> getDonantes();

  DonanteDto createDonante(DonantePostDto donantePostDto);

  DonanteDto updateDonante(Long id, DonantePostDto donantePostDto);

  void deleteDonante(Long id);
}
