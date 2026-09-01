package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;

import java.util.List;

public interface DonacionRepository
{
  DonacionEntrante getDonacion(Long id);

  List<DonacionEntrante> getDonaciones();

  DonacionSegmentada getDonacionSegmentada(Long id);

  DonacionEntrante createDonacion(DonacionEntrante donacionEntrante);

  void createDonacionSegmentada(List<DonacionSegmentada> donacionesSegmentadas);

  List<DonacionSegmentada> getDonacionesSegmentadas();

  List<DonacionSegmentada> getDonacionesByEstado(String estadoDonacion);

  List<DonacionSegmentada> getDonacionesByDonanteId(Long donanteId);

  DonacionEntrante deleteDonacionEntrante(Long id);

  void deleteDonacionSegmentada(Long id);

  int contarDonacionesUltimoTrimestre(Long entidadId);
}
