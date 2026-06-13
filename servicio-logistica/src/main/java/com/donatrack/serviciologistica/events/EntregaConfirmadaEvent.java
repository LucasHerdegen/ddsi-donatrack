package com.donatrack.serviciologistica.events;

import lombok.AccessLevel;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
public class EntregaConfirmadaEvent
{
  private final Long entregaId;

  @Getter(AccessLevel.NONE)
  private final List<String> fotos;

  public EntregaConfirmadaEvent(Long entregaId, List<String> fotos)
  {
    this.entregaId = entregaId;
    this.fotos = fotos != null ? new ArrayList<>(fotos) : new ArrayList<>();
  }

  public List<String> getFotos()
  {
    return this.fotos == null ? Collections.emptyList() : Collections.unmodifiableList(this.fotos);
  }
}
