package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.states.EstadoDonacion;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaDto;

import java.util.List;

public interface DonacionRepository
{
  DonacionEntrante getDonacion(Long id);

  DonacionSegmentada getDonacionSegmentada(Long id);

  DonacionEntrante createDonacion(DonacionEntrante donacionEntrante);

  void createDonacionSegmentada(List<DonacionSegmentada> donacionesSegmentadas);

  List<DonacionSegmentada> getDonacionesSegmentadas();

  List<DonacionSegmentada> getDonacionesByEstado(String estadoDonacion);

  List<DonacionSegmentada> getDonacionesByDonanteId(Long donanteId);

  DonacionEntrante deleteDonacionEntrante(Long id);

  void deleteDonacionSegmentada(Long id);
}
