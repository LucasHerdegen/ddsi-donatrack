package com.donatrack.servicioincentivos.domain.mision;

import static com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion.ENTREGADA;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.dto.CompletitudMision;
import lombok.Getter;
import java.util.List;

@Getter
public class DonacionesExitosas implements TipoMision{



  public int estadoActual(Donante donante) {
     return (int) donante.getDonaciones().stream().filter(d -> d.getEstado() == ENTREGADA).count();
  }

  public boolean estaCompletada(Donante donante, Donacion donacion, int cantidad){
    return this.estadoActual(donante) <= cantidad ;
  }
}
