package com.donatrack.servicioincentivos.domain.mision;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import lombok.Getter;
import java.util.List;

@Getter
public class Completitud extends Mision{
  private int objetivoCategorias;

  public Completitud(Long id, String nombre, String descripcion, Insignia insignia, int objetivoCategorias) {
    super(id, nombre, descripcion, insignia);
    this.objetivoCategorias = objetivoCategorias;
  }

  public boolean estaCompletada(Donante donante) {
    List<Donacion> historialDonaciones = donante.getHistorialDonaciones();

    if (historialDonaciones.isEmpty()){
      return false;
    }

    long cantidadDeSucat = historialDonaciones.stream().map(Donacion::getCategoria).distinct().count();

    return objetivoCategorias <= cantidadDeSucat;
  }
}
