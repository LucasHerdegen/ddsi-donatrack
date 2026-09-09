package com.donatrack.serviciologistica.domain.entregas;

import com.fasterxml.jackson.datatype.jsr310.ser.OffsetDateTimeSerializer;
import dev.morphia.annotations.Reference;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.time.OffsetDateTime;
import java.util.Date;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@SuppressFBWarnings("EI_EXPOSE_REP")
public class Parada {
  private int numero;

  @Reference
  private Entrega entrega;

  private OffsetDateTime tiempoArribo;

  public Parada(int numero, Entrega entrega, OffsetDateTime tiempoArribo) {
    this.numero = numero;
    this.entrega = entrega;
    this.tiempoArribo = tiempoArribo;
  }
}
