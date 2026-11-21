package com.donatrack.serviciologistica.events;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.Getter;

@Getter
@SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class EntregaFallidaEvent {
  private final Long entregaId;
  private final String motivo;

  public EntregaFallidaEvent(Long entregaId) {
    this(entregaId, null);
  }

  public EntregaFallidaEvent(Long entregaId, String motivo) {
    this.entregaId = entregaId;
    this.motivo = motivo;
  }
}
