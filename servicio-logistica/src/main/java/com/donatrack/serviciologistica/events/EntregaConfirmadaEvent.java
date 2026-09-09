package com.donatrack.serviciologistica.events;

import lombok.AccessLevel;
import lombok.Getter;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@edu.umd.cs.findbugs.annotations.SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class EntregaConfirmadaEvent
{
  private final ObjectId entregaId;

  @Getter(AccessLevel.NONE)
  private final List<String> fotos;

  public EntregaConfirmadaEvent(ObjectId entregaId, List<String> fotos)
  {
    this.entregaId = entregaId;
    this.fotos = fotos != null ? new ArrayList<>(fotos) : new ArrayList<>();
  }

  public List<String> getFotos()
  {
    return this.fotos == null ? Collections.emptyList() : Collections.unmodifiableList(this.fotos);
  }
}
