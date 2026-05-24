package com.donatrack.servicioincentivos.domain.mision;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.dto.CompletitudMision;
import lombok.Getter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
public class Completitud extends Mision{
  @Getter(lombok.AccessLevel.NONE)
  private Set<String> cantidadDeCat = new HashSet<>();

  public Completitud(Long id, String nombre, String descripcion, Insignia insignia, int objetivoCategorias) {
    super(id, nombre, descripcion, insignia, null,objetivoCategorias);
  }

  public int estadoActual(Donante donante) {
    return cantidadDeCat.size();
  }

  public boolean estaCompletada(Donante donante, Donacion donacion) {

    cantidadDeCat.add(donacion.getCategoria().getNombre());

    return this.getCantidadTotal() <= cantidadDeCat.size();
  }
}
