package com.donatrack.serviciodonaciones.events;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@RequiredArgsConstructor
@Getter
@ToString
public class DonanteInactivoEvent
{
  private final Long donanteId;
  private final int diasInactivo;
}
