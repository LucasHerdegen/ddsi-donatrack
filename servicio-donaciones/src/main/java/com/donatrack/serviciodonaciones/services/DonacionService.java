package com.donatrack.serviciodonaciones.services;

import com.donatrack.serviciodonaciones.dtos.DonacionEntranteDto;
import com.donatrack.serviciodonaciones.dtos.DonacionEntrantePostDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;

import java.util.List;

public interface DonacionService
{
  DonacionEntranteDto createDonacion(DonacionEntrantePostDto dto);

  DonacionEntranteDto getDonacion(Long id);

  DonacionSegmentadaDto changeDonacionState(Long id, ComandoTransicionDto comandoTransicion);

  List<DonacionSegmentadaDto> getDonacionesSegmentadas();
}
