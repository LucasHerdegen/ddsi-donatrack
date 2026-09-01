package com.donatrack.serviciologistica.events;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;

@RequiredArgsConstructor
@Getter
@edu.umd.cs.findbugs.annotations.SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class EntregaIniciadaEvent
{
  private final ObjectId entregaId;
}
