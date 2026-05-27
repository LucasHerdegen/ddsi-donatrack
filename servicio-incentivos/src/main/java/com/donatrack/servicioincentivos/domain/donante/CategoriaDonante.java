package com.donatrack.servicioincentivos.domain.donante;


import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import java.util.ArrayList;
import java.util.List;
import com.donatrack.servicioincentivos.services.implem.DonanteServiceImplem;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
public abstract class CategoriaDonante {
  private final String nombre;
  private final List<Mision> misiones;
  public List<Mision> getMisiones() {
    return new ArrayList<>(misiones);
  }

  public CategoriaDonante(String nombre, List<Mision> misiones) {
    this.nombre = nombre;
    this.misiones = new ArrayList<>(misiones);


  }
  public ResultadoDonacion nuevaDonacion(Donante donante, Donacion donacion ){
    String nombreMision = null;
    String nombreCategoria = null;

    if(!misiones.isEmpty() && misiones.getFirst().estaCompletada(donante, donacion)){
      Mision misionCompletada = misiones.removeFirst();
      nombreMision = misionCompletada.getNombre();

      this.asignarInsignia(donante);
      donante.completarMision(misionCompletada);

      if (misiones.isEmpty()) {
        this.pasarSiguienteCategoria(donante);
        nombreCategoria = donante.getCategoria().getNombre();
      }
    }
    return new ResultadoDonacion(nombreMision, nombreCategoria);
  }



  public String getNombreMisionActual(){
    return misiones.getFirst().getNombre();
  }

  public abstract void pasarSiguienteCategoria(Donante donante);

  public void asignarInsignia(Donante donante) {
    donante.setMesesEnRacha(0) ;
    donante.agregarInsignia(misiones.getFirst().getInsignia());
  }
}
