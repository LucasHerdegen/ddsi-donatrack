package com.donatrack.servicioincentivos.domain.mision;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class Mision {
  private Long id;
  protected final String nombre;
  protected final String descripcion;
  private final Insignia insignia;
  @Setter
  private LocalDate fechaFinalizacion;
  private final int cantidadTotal;
  private TipoMision tipoMision;
  private Long sigMisionId;


  public boolean estaCompletada(Donante donante, Donacion donacion){
    return tipoMision.estaCompletada(donante,donacion, cantidadTotal);
  }
  public int estadoActual(Donante donante){
    return tipoMision.estadoActual(donante);
  }

  //copia mision
  public Mision(Mision otraMision) {
    this.id = otraMision.id;
    this.nombre = otraMision.nombre;
    this.descripcion = otraMision.descripcion;
    this.insignia = otraMision.insignia;
    this.fechaFinalizacion = otraMision.fechaFinalizacion;
    this.cantidadTotal = otraMision.cantidadTotal;
    this.tipoMision = otraMision.tipoMision;
    this.sigMisionId = otraMision.sigMisionId;
  }

}
