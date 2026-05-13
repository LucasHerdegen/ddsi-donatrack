package com.donatrack.servicioincentivos.domain.donante;


import com.donatrack.servicioincentivos.domain.mision.Mision;
import java.util.List;

public class Sostenedor extends CategoriaDonante{

  public Sostenedor(String nombre, List<Mision> misiones) {
    super(nombre, misiones);
  }
  @Override
  public void pasarSiguienteCategoria(Donante donante) {
    //TODO
  }
}
