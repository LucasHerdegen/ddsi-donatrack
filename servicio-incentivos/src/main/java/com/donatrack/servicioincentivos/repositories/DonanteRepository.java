package com.donatrack.servicioincentivos.repositories;

import com.donatrack.servicioincentivos.domain.donante.CategoriaDonante;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import java.util.List;

public interface DonanteRepository {
  Donante getDonante(Long id);
  List<Donante> getAllDonantes();

  String siguienteCategoria(String categoriaActual);

  Mision proximaMision(CategoriaDonante categoriaDonante);
}
