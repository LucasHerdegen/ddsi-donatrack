package com.donatrack.servicioincentivos.repositories;

import com.donatrack.servicioincentivos.domain.donante.Donante;

public interface DonanteRepository {
  Donante getDonante(Long id);
}
