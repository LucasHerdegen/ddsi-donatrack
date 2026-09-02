package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;

import java.util.List;

public interface DonanteRepository
{
  Donante getDonante(Long id);

  List<Donante> getDonantes();

  Donante createDonante(Donante donante);

  Donante updateDonante(Donante donante);

  void deleteDonante(Long id);
}
