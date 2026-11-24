package com.donatrack.serviciologistica.events;

import lombok.Getter;

@Getter
public class EntregaConfirmadaEvent {
  private final Long entregaId;

  public EntregaConfirmadaEvent(Long entregaId) {
    this.entregaId = entregaId;
  }
}
