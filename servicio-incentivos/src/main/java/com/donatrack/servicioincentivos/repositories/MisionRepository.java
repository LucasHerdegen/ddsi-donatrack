package com.donatrack.servicioincentivos.repositories;

import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import java.util.List;

public interface MisionRepository {
   Mision getMisionColaborador(Long id);
   Mision getMisionSostenedor(Long id);
   Mision getMisionTrasformador(Long id);
   List<Mision> getMisionesColaborador();
    List<Mision> getMisionesSostenedor();
    List<Mision> getMisionesTrasformador();
}
