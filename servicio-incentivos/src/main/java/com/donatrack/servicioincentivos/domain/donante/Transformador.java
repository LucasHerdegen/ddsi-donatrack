package com.donatrack.servicioincentivos.domain.donante;

import com.donatrack.servicioincentivos.domain.mision.Mision;
import java.util.ArrayList;
import java.util.List;

public class Transformador extends CategoriaDonante{
  public Transformador(String nombre, List<Mision> misiones) {
    super(nombre, misiones);
  }

  @Override
  public void pasarSiguienteCategoria(Donante donante) {
    //no hace nada xque no hay cat
  }
}
