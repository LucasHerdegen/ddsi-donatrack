package com.donatrack.servicioincentivos.domain.mision;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@AllArgsConstructor
public abstract class Mision {
  private Long id;
  protected final String nombre;
  protected final String descripcion;
  private final Insignia insignia;
  @Setter
  private LocalDate fechaFinalizacion;
  private final int cantidadTotal;


  public abstract boolean estaCompletada(Donante donante, Donacion donacion);
  public abstract int estadoActual(Donante donante);

}
