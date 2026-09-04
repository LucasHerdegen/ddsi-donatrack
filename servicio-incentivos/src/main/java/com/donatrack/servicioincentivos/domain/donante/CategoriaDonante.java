package com.donatrack.servicioincentivos.domain.donante;


import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import java.util.ArrayList;
import java.util.List;
import com.donatrack.servicioincentivos.repositories.implem.MisionesRepositoryImplem;
import lombok.AccessLevel;
import lombok.Getter;

@Getter
public class CategoriaDonante {
  private String nombre;
  private Mision misionActual;
  MisionesRepositoryImplem repositorio;

  public CategoriaDonante(String nombre, Mision mision, MisionesRepositoryImplem repository) {
    this.nombre = nombre;
    this.misionActual = new Mision(mision);
    this.repositorio = repository;

  }
  public Mision getMisionActual() {

    if (this.misionActual == null) {
      return null;
    }
    //copia
    return new Mision(this.misionActual);
  }
  public ResultadoDonacion nuevaDonacion(Donante donante, Donacion donacion ){
    String nombremision = null;
    String categoriaSuperada = null;
    //TODO cambiar las cosas de como agarro la donacion, ahora la no es una lista de donaciones
    //me fijo que la mision se cumpla y si esta en null la siguente signfica que es la ultima entonces
    //paso la categoria para que lo hagan subir, antes hablaba con el repo
    if(misionActual != null && misionActual.estaCompletada(donante, donacion)){
      nombremision=misionActual.getNombre();
      //service es quien pasa de categoria l donate
      if (misionActual.getSigMisionId() == null) {
        categoriaSuperada=nombre;
      }
    }
    return new ResultadoDonacion(nombremision, categoriaSuperada);
  }
  //todo verificar que hacee eta funcion
  public void asignarInsignia(Donante donante, Mision mision) {
    donante.setMesesEnRacha(0) ;
    donante.agregarInsignia(mision.getInsignia());
  }
}
