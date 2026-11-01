package com.donatrack.servicioincentivos.repositories;

import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import java.util.List;

public interface DonanteRepository {
  Donante getDonante(Long id);
  List<Donante> getAllDonantes();
  Mision getMision(Long id);
  Donante getDonantePorDonacion(Long donacionId);
  boolean existe(Long id);
  void guardar(Donante donante);
}
