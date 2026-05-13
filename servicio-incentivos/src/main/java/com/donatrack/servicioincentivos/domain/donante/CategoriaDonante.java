package com.donatrack.servicioincentivos.domain.donante;


import com.donatrack.servicioincentivos.domain.mision.Mision;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
public abstract class CategoriaDonante {
  private final String nombre;
  private final List<Mision> misiones;

  public CategoriaDonante(String nombre, List<Mision> misiones) {
    this.nombre = nombre;
    this.misiones = List.copyOf(misiones);
  }


  public abstract void pasarSiguienteCategoria(Donante donante);

  public void asignarInsignia(Donante donante) {
    //TODO
  }
}
