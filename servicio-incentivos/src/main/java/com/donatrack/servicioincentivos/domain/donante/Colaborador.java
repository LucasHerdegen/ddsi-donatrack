package com.donatrack.servicioincentivos.domain.donante;


import com.donatrack.servicioincentivos.domain.mision.Mision;
import java.util.ArrayList;
import java.util.List;

public class Colaborador extends CategoriaDonante{
  public Colaborador(String nombre, List<Mision> misiones) {
    super(nombre, misiones);
  }
  @Override
  public void pasarSiguienteCategoria(Donante donante) {
    donante.cambiarCategoria(new Sostenedor("Sostenedor",new ArrayList<>() ));
    //TODO saber de dondede saco la categoria
  }
}
