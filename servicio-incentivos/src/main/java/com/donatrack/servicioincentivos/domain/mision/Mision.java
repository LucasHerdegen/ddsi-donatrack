package com.donatrack.servicioincentivos.domain.mision;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.dto.CompletitudMision;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public abstract class Mision {
  private Long id;
  protected final String nombre;
  protected final String descripcion;
  private final Insignia insignia;

  public abstract boolean estaCompletada(Donante donante, Donacion donacion);
  public abstract CompletitudMision estadoActual(Donante donante);

}
