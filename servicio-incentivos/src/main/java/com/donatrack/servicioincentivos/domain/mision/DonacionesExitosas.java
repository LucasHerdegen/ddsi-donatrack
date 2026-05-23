package com.donatrack.servicioincentivos.domain.mision;

import static com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion.ENTREGADA;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.dto.CompletitudMision;
import lombok.Getter;
import java.util.List;

@Getter
public class DonacionesExitosas extends Mision{
  private int objetivoDonaciones;
  private int cantidadDonacionesExitosas;

  public DonacionesExitosas(Long id, String nombre, String descripcion, Insignia insignia, int objetivoDonaciones) {
    super(id, nombre, descripcion, insignia, null);
    this.objetivoDonaciones = objetivoDonaciones;
  }
  @Override
  public CompletitudMision estadoActual(Donante donante) {
    return new CompletitudMision(nombre, objetivoDonaciones, cantidadDonacionesExitosas);
  }

  public boolean estaCompletada(Donante donante, Donacion donacion){
    if(donacion.getEstado() == ENTREGADA) {
    cantidadDonacionesExitosas++;
    }
    return objetivoDonaciones <= cantidadDonacionesExitosas ;
  }
}
