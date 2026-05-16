package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;

public interface DonanteRepository
{
  Donante getDonante(Long id);
}
