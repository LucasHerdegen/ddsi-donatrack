package com.donatrack.serviciodonaciones.services;

import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntranteDto;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntrantePostDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;

import java.util.List;

import org.springframework.data.domain.Page;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaQuery;

public interface DonacionService
{
  DonacionEntranteDto createDonacion(Long donanteId, DonacionEntrantePostDto dto);

  DonacionEntranteDto getDonacion(Long id);

  DonacionSegmentadaDto changeDonacionState(Long id, ComandoTransicionDto comandoTransicion);

  Page<DonacionSegmentadaDto> getDonacionesSegmentadas(DonacionSegmentadaQuery query);

  List<DonacionSegmentadaDto> getDonacionesByDonanteId(Long donanteId);

  DonacionEntranteDto deleteDonacionEntrante(Long id);
}
