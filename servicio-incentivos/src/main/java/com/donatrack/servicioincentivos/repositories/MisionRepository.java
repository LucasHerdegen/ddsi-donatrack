package com.donatrack.servicioincentivos.repositories;

import com.donatrack.servicioincentivos.domain.donante.CategoriaMisiones;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import java.util.List;

public interface MisionRepository {

   CategoriaMisiones nuevaCategoria(String nombreDeLaCategoriaVieja);

}
