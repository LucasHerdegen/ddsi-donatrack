package com.donatrack.serviciologistica.domain.entregas;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Reference;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity(useDiscriminator = false)
@SuppressFBWarnings("EI_EXPOSE_REP")
public class Parada {
  private int numero;

  @Reference
  private Entrega entrega;

  private OffsetDateTime tiempoArribo;
  private boolean replanificada;

  public Parada(int numero, Entrega entrega, OffsetDateTime tiempoArribo) {
    this.numero = numero;
    this.entrega = entrega;
    this.tiempoArribo = tiempoArribo;
    this.replanificada = false;
  }
}
