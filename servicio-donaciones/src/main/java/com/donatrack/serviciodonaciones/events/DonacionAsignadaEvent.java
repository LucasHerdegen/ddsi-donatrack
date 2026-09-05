package com.donatrack.serviciodonaciones.events;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@RequiredArgsConstructor
@Getter
@ToString
public class DonacionAsignadaEvent
{
  private final Long donacionId;
  private final Long donanteId;
  private final Long entidadBeneficiariaId;
}
