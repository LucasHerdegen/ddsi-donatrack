package com.donatrack.serviciologistica.events;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class EntregaFallidaEvent
{
  private final Long entregaId;
}
