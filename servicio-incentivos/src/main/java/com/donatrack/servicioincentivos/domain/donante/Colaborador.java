package com.donatrack.servicioincentivos.domain.donante;


import com.donatrack.servicioincentivos.domain.mision.Mision;
import com.donatrack.servicioincentivos.repositories.MisionRepository;
import com.donatrack.servicioincentivos.repositories.implem.MisionesRepositoryImplem;
import java.util.ArrayList;
import java.util.List;

public class Colaborador extends CategoriaDonante{
  public Colaborador(String nombre, List<Mision> misiones) {
    super(nombre, misiones);
  }
  @Override
  public void pasarSiguienteCategoria(Donante donante) {
    MisionesRepositoryImplem repo = new MisionesRepositoryImplem();

    donante.cambiarCategoria(new Sostenedor("Sostenedor", repo.getMisionesSostenedor() ));
  }
}
