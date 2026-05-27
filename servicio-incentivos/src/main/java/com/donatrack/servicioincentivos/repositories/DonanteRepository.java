package com.donatrack.servicioincentivos.repositories;

import com.donatrack.servicioincentivos.domain.donante.Donante;
import java.util.List;

public interface DonanteRepository {
  Donante getDonante(Long id);
  List<Donante> getAllDonantes();

}
