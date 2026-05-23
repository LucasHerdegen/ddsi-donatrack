package com.donatrack.servicioincentivos.domain.mision;

import static com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion.ENTREGADA;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.dto.CompletitudMision;
import lombok.Getter;
import java.util.Comparator;
import java.util.List;

@Getter

public class HabilDonador extends Mision {

  private int objetivoBienes;
  private int maximoDonado = 0;

  public HabilDonador(Long id, String nombre, String descripcion, Insignia insignia, int objetivoBienes) {
    super(id, nombre, descripcion, insignia, null);
    this.objetivoBienes = objetivoBienes;
  }
  public CompletitudMision estadoActual(Donante donante) {
    return new CompletitudMision(nombre, objetivoBienes, maximoDonado);
  }

  public boolean estaCompletada(Donante donante, Donacion donacion){
    maximoDonado= Math.max(maximoDonado, donacion.getCantidadItems());
    return objetivoBienes <= maximoDonado;
  }
}
