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

  public HabilDonador(Long id, String nombre, String descripcion, Insignia insignia, int objetivoBienes) {
    super(id, nombre, descripcion, insignia);
    this.objetivoBienes = objetivoBienes;
  }
  public CompletitudMision estadoActual(Donante donante) {
    return new CompletitudMision(nombre, objetivoBienes, this.cantidadcompletada(donante));
  }

  public long cantidadcompletada(Donante donante) {
    List<Donacion> historialDonaciones = donante.getHistorialDonaciones();

    if (historialDonaciones.isEmpty()){
      return 0;
    }

    return historialDonaciones.stream().mapToInt(Donacion::getCantidadItems).max().orElse(0);

  }
  public boolean estaCompletada(Donante donante){

    long maxBienes = this.cantidadcompletada(donante);

    return objetivoBienes < maxBienes;
  }
}
