package com.donatrack.serviciodonaciones.events;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class DonacionEntregadaEvent
{
  private final Long donacionId;
  private final Long donanteId;
  private final Long entidadBeneficiariaId;
}
