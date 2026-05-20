package com.donatrack.servicioincentivos.domain.mision;

import static com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion.ENTREGADA;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import lombok.Getter;
import java.util.List;

@Getter
public class DonacionesExitosas extends Mision{
  private int objetivoDonaciones;

  public DonacionesExitosas(Long id, String nombre, String descripcion, Insignia insignia, int objetivoDonaciones) {
    super(id, nombre, descripcion, insignia);
    this.objetivoDonaciones = objetivoDonaciones;
  }

  public boolean estaCompletada(Donante donante){
    List<Donacion> historialDonaciones = donante.getHistorialDonaciones();

    if (historialDonaciones.isEmpty()){
      return false;
    }
    long donacionesEcitosas = historialDonaciones.stream().filter(D ->D.getEstado() == ENTREGADA).count();
    return objetivoDonaciones <= donacionesEcitosas ;
  }
}
