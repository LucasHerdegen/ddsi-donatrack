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

  public DonacionesExitosas(Long id, String nombre, String descripcion, Insignia insignia, int objetivoDonaciones) {
    super(id, nombre, descripcion, insignia);
    this.objetivoDonaciones = objetivoDonaciones;
  }
  @Override
  public CompletitudMision estadoActual(Donante donante) {
    return new CompletitudMision(nombre, objetivoDonaciones, this.cantidadcompletada(donante));
  }
  public long cantidadcompletada(Donante donante) {
    List<Donacion> historialDonaciones = donante.getHistorialDonaciones();

    if (historialDonaciones.isEmpty()){
      return 0;
    }

    return historialDonaciones.stream().filter(D ->D.getEstado() == ENTREGADA).count();

  }
  public boolean estaCompletada(Donante donante){

    long donacionesEcitosas = this.cantidadcompletada(donante);
    return objetivoDonaciones <= donacionesEcitosas ;
  }
}
