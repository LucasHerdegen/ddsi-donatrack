package com.donatrack.servicioincentivos.domain.mision;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import lombok.Getter;
import java.util.List;

@Getter

public class HabilDonador extends Mision {

  private int objetivoBienes;

  public HabilDonador(Long id, String nombre, String descripcion, Insignia insignia, int objetivoBienes) {
    super(id, nombre, descripcion, insignia);
    this.objetivoBienes = objetivoBienes;
  }

  public boolean estaCompletada(Donante donante){
    List<Donacion> historialDonaciones = donante.getHistorialDonaciones();

    if (historialDonaciones.isEmpty()){
      return false;
    }

    return historialDonaciones.stream().anyMatch(d -> d.getCantidadItems() > objetivoBienes);
  }
}
