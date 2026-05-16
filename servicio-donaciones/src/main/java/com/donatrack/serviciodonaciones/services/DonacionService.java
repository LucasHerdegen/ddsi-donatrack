package com.donatrack.serviciodonaciones.services;

import com.donatrack.serviciodonaciones.dtos.DonacionEntranteDto;
import com.donatrack.serviciodonaciones.dtos.DonacionEntrantePostDto;

public interface DonacionService
{
  DonacionEntranteDto createDonacion(DonacionEntrantePostDto dto);

  DonacionEntranteDto getDonacion(Long id);
}
