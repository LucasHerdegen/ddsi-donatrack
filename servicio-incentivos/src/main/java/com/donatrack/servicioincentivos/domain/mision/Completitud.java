package com.donatrack.servicioincentivos.domain.mision;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.dto.CompletitudMision;
import lombok.Getter;
import java.util.List;

@Getter
public class Completitud extends Mision{
  private int objetivoCategorias;

  public Completitud(Long id, String nombre, String descripcion, Insignia insignia, int objetivoCategorias) {
    super(id, nombre, descripcion, insignia);
    this.objetivoCategorias = objetivoCategorias;
  }

  public CompletitudMision estadoActual(Donante donante) {
    return new CompletitudMision(nombre, objetivoCategorias, this.cantidadcompletada(donante));
  }

  public long cantidadcompletada(Donante donante) {
    List<Donacion> historialDonaciones = donante.getHistorialDonaciones();

    if (historialDonaciones.isEmpty()){
      return 0;
    }

    return historialDonaciones.stream().map(Donacion::getCategoria).distinct().count();

  }

  public boolean estaCompletada(Donante donante) {


    long cantidadDeSucat = this.cantidadcompletada(donante);

    return objetivoCategorias <= cantidadDeSucat;
  }
}
