package com.donatrack.servicioincentivos.domain.donante;


import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import java.util.ArrayList;
import java.util.List;
import com.donatrack.servicioincentivos.repositories.implem.MisionesRepositoryImplem;
import lombok.Getter;

@Getter
public class CategoriaDonante {
  private String nombre;
  private List<Mision> misiones;
  public List<Mision> getMisiones() {
    return new ArrayList<>(misiones);
  }
  MisionesRepositoryImplem repositorio;

  public CategoriaDonante(String nombre, List<Mision> misiones, MisionesRepositoryImplem repository) {
    this.nombre = nombre;
    this.misiones = new ArrayList<>(misiones);
    this.repositorio = repository;

  }
  public ResultadoDonacion nuevaDonacion(Donante donante, Donacion donacion ){
    String nombreMision = null;
    String nombreNuevaCategoria = null;

    if(!misiones.isEmpty() && misiones.getFirst().estaCompletada(donante, donacion)){
      Mision misionCompletada = misiones.removeFirst();
      nombreMision = misionCompletada.getNombre();

      this.asignarInsignia(donante, misionCompletada);
      donante.completarMision(misionCompletada);

      if (misiones.isEmpty()) {
        this.pasarSiguienteCategoria();
        nombreNuevaCategoria = nombre;
      }
    }
    return new ResultadoDonacion(nombreMision, nombreNuevaCategoria);
  }



  public String getNombreMisionActual(){
    return misiones.getFirst().getNombre();
  }

  public void pasarSiguienteCategoria() {
    CategoriaMisiones nuevaCategoria = repositorio.nuevaCategoria(nombre);

    nombre = nuevaCategoria.getCategoria();
    misiones = nuevaCategoria.getMisiones();
  }

  public void asignarInsignia(Donante donante, Mision mision) {
    donante.setMesesEnRacha(0) ;
    donante.agregarInsignia(mision.getInsignia());
  }
}
